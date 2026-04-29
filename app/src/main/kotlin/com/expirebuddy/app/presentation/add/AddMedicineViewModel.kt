package com.expirebuddy.app.presentation.add

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.expirebuddy.app.domain.model.Medicine
import com.expirebuddy.app.domain.usecase.AddMedicineUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.time.format.DateTimeParseException
import java.util.Locale
import javax.inject.Inject

data class AddMedicineUiState(
    val saving: Boolean = false,
    val errorMessage: String? = null,
    val saved: Boolean = false,
)

data class ParsedMedicineFields(
    val name: String? = null,
    val brand: String? = null,
    val batch: String? = null,
    val expiryYmd: String? = null,
)

@HiltViewModel
class AddMedicineViewModel @Inject constructor(
    private val addMedicineUseCase: AddMedicineUseCase,
) : ViewModel() {
    private val _uiState = MutableStateFlow(AddMedicineUiState())
    val uiState: StateFlow<AddMedicineUiState> = _uiState.asStateFlow()

    fun save(
        name: String,
        brand: String,
        batch: String,
        expiryYmd: String,
        quantityText: String,
        unit: String,
        patientName: String,
        dosageDetails: String,
        prescriptionUri: String?,
        reminderTimes: List<String>,
    ) {
        viewModelScope.launch {
            _uiState.update { it.copy(saving = true, errorMessage = null) }
            val trimmedName = name.trim()
            if (trimmedName.isEmpty()) {
                _uiState.update {
                    it.copy(saving = false, errorMessage = "Name is required")
                }
                return@launch
            }
            val millis = parseExpiryMillis(expiryYmd)
            if (millis == null) {
                _uiState.update {
                    it.copy(
                        saving = false,
                        errorMessage = "Use expiry date yyyy-MM-dd",
                    )
                }
                return@launch
            }
            val qty = quantityText.toIntOrNull()?.coerceAtLeast(1) ?: 1
            runCatching {
                addMedicineUseCase(
                    Medicine(
                        name = trimmedName,
                        brand = brand.trim(),
                        batchNumber = batch.trim(),
                        expiryDateMillis = millis,
                        quantity = qty,
                        unit = unit.trim().ifEmpty { "tablets" },
                        patientName = patientName.trim().takeIf { it.isNotEmpty() },
                        dosageDetails = dosageDetails.trim().takeIf { it.isNotEmpty() },
                        prescriptionUri = prescriptionUri,
                        reminderTimes = reminderTimes,
                    ),
                )
            }.onSuccess {
                _uiState.update { it.copy(saving = false, saved = true) }
            }.onFailure { e ->
                _uiState.update {
                    it.copy(saving = false, errorMessage = e.message ?: "Could not save")
                }
            }
        }
    }

    private fun parseExpiryMillis(expiryYmd: String): Long? {
        val trimmed = expiryYmd.trim()
        if (trimmed.isEmpty()) return null
        val fmt = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).apply {
            isLenient = false
        }
        return runCatching { fmt.parse(trimmed)?.time }.getOrNull()
    }

    fun parseOcrText(rawText: String): ParsedMedicineFields {
        val lines = rawText
            .split("\n")
            .map { it.trim() }
            .filter { it.isNotBlank() }

        val brandLine = lines.firstOrNull { it.startsWith("brand", ignoreCase = true) }
            ?.substringAfter(":", "")
            ?.trim()
            ?.takeIf { it.isNotBlank() }

        val batchRegex = Regex(
            pattern = "(batch|lot|bn|batch no\\.?|lot no\\.?)\\s*[:#-]?\\s*([A-Za-z0-9-]{3,})",
            option = RegexOption.IGNORE_CASE,
        )
        val batch = lines.asSequence()
            .mapNotNull { line -> batchRegex.find(line)?.groupValues?.getOrNull(2) }
            .firstOrNull()

        val expiry = lines.asSequence()
            .mapNotNull { extractExpiryYmd(it) }
            .firstOrNull()

        val skipKeywords = setOf(
            "exp",
            "expiry",
            "expires",
            "batch",
            "lot",
            "mfg",
            "manufactured",
            "ingredients",
            "dosage",
            "warning",
        )
        val name = lines.firstOrNull { line ->
            val lower = line.lowercase(Locale.getDefault())
            skipKeywords.none { keyword -> lower.contains(keyword) } &&
                line.any { it.isLetter() } &&
                line.length in 3..60
        }

        return ParsedMedicineFields(
            name = name,
            brand = brandLine,
            batch = batch,
            expiryYmd = expiry,
        )
    }

    private fun extractExpiryYmd(line: String): String? {
        val normalized = line.replace(",", " ")

        val yyyyMmDd = Regex("""\b(20\d{2})[-/](\d{1,2})[-/](\d{1,2})\b""")
            .find(normalized)
            ?.groupValues
            ?.drop(1)
        if (yyyyMmDd != null) {
            return toYmd(yyyyMmDd[0].toInt(), yyyyMmDd[1].toInt(), yyyyMmDd[2].toInt())
        }

        val ddMmYyyy = Regex("""\b(\d{1,2})[-/](\d{1,2})[-/](20\d{2})\b""")
            .find(normalized)
            ?.groupValues
            ?.drop(1)
        if (ddMmYyyy != null) {
            return toYmd(ddMmYyyy[2].toInt(), ddMmYyyy[1].toInt(), ddMmYyyy[0].toInt())
        }

        val monDdYyyy = Regex("""\b([A-Za-z]{3,9})\s+(\d{1,2})\s+(20\d{2})\b""")
            .find(normalized)
            ?.groupValues
            ?.drop(1)
        if (monDdYyyy != null) {
            val month = parseMonth(monDdYyyy[0]) ?: return null
            return toYmd(monDdYyyy[2].toInt(), month, monDdYyyy[1].toInt())
        }

        val mmYyyy = Regex("""\b(\d{1,2})[-/](20\d{2})\b""")
            .find(normalized)
            ?.groupValues
            ?.drop(1)
        if (mmYyyy != null) {
            return toYmd(mmYyyy[1].toInt(), mmYyyy[0].toInt(), 1)
        }
        return null
    }

    private fun parseMonth(value: String): Int? {
        val cleaned = value.take(3).lowercase(Locale.getDefault())
        return when (cleaned) {
            "jan" -> 1
            "feb" -> 2
            "mar" -> 3
            "apr" -> 4
            "may" -> 5
            "jun" -> 6
            "jul" -> 7
            "aug" -> 8
            "sep" -> 9
            "oct" -> 10
            "nov" -> 11
            "dec" -> 12
            else -> null
        }
    }

    private fun toYmd(year: Int, month: Int, day: Int): String? {
        return try {
            LocalDate.of(year, month, day).format(DateTimeFormatter.ISO_LOCAL_DATE)
        } catch (_: DateTimeParseException) {
            null
        } catch (_: Exception) {
            null
        }
    }
}
