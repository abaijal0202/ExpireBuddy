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
import java.util.Locale
import javax.inject.Inject

data class AddMedicineUiState(
    val saving: Boolean = false,
    val errorMessage: String? = null,
    val saved: Boolean = false,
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
        mfgYmd: String,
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
            val expiryMillis = parseYmdMillis(expiryYmd)
            if (expiryMillis == null) {
                _uiState.update {
                    it.copy(
                        saving = false,
                        errorMessage = "Use expiry date yyyy-MM-dd",
                    )
                }
                return@launch
            }
            val mfgMillis: Long?
            if (mfgYmd.isBlank()) {
                mfgMillis = null
            } else {
                mfgMillis = parseYmdMillis(mfgYmd)
                if (mfgMillis == null) {
                    _uiState.update {
                        it.copy(
                            saving = false,
                            errorMessage = "Use mfg date yyyy-MM-dd",
                        )
                    }
                    return@launch
                }
                if (mfgMillis > expiryMillis) {
                    _uiState.update {
                        it.copy(
                            saving = false,
                            errorMessage = "Mfg date must be before the expiry date",
                        )
                    }
                    return@launch
                }
            }
            val qty = quantityText.toIntOrNull()?.coerceAtLeast(1) ?: 1
            runCatching {
                addMedicineUseCase(
                    Medicine(
                        name = trimmedName,
                        brand = brand.trim(),
                        batchNumber = batch.trim(),
                        expiryDateMillis = expiryMillis,
                        mfgDateMillis = mfgMillis,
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

    private fun parseYmdMillis(ymd: String): Long? {
        val trimmed = ymd.trim()
        if (trimmed.isEmpty()) return null
        val fmt = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).apply {
            isLenient = false
        }
        return runCatching { fmt.parse(trimmed)?.time }.getOrNull()
    }
}
