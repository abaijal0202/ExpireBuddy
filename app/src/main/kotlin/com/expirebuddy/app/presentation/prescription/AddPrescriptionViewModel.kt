package com.expirebuddy.app.presentation.prescription

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.expirebuddy.app.domain.model.Prescription
import com.expirebuddy.app.domain.usecase.AddPrescriptionUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class ParsedPrescription(
    val patientName: String? = null,
    val problem: String? = null,
    val medicine: String? = null,
    val dosage: String? = null,
    val days: String? = null
)

data class AddPrescriptionUiState(
    val saving: Boolean = false,
    val errorMessage: String? = null,
    val saved: Boolean = false,
)

@HiltViewModel
class AddPrescriptionViewModel @Inject constructor(
    private val addPrescriptionUseCase: AddPrescriptionUseCase,
) : ViewModel() {

    private val _uiState = MutableStateFlow(AddPrescriptionUiState())
    val uiState: StateFlow<AddPrescriptionUiState> = _uiState.asStateFlow()

    fun save(
        patientName: String,
        problem: String,
        medicine: String,
        dosage: String,
        days: String,
    ) {
        val trimmedPatientName = patientName.trim()
        val trimmedMedicine = medicine.trim()
        if (trimmedPatientName.isEmpty() && trimmedMedicine.isEmpty()) {
            _uiState.update {
                it.copy(errorMessage = "Enter at least a patient name or medicine")
            }
            return
        }
        viewModelScope.launch {
            _uiState.update { it.copy(saving = true, errorMessage = null) }
            runCatching {
                addPrescriptionUseCase(
                    Prescription(
                        patientName = trimmedPatientName.takeIf { it.isNotEmpty() },
                        problem = problem.trim().takeIf { it.isNotEmpty() },
                        medicine = trimmedMedicine.takeIf { it.isNotEmpty() },
                        dosage = dosage.trim().takeIf { it.isNotEmpty() },
                        days = days.trim().takeIf { it.isNotEmpty() },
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

    fun parseOcrText(rawText: String): ParsedPrescription {
        val lines = rawText.split("\n").map { it.trim() }.filter { it.isNotBlank() }

        var patientName: String? = null
        var problem: String? = null
        var medicine: String? = null
        var dosage: String? = null
        var days: String? = null

        val nameRegex = Regex("(?i)(name|patient|pt)\\s*[:\\-]?\\s*([a-zA-Z\\s]{3,})")
        val problemRegex = Regex("(?i)(dx|diag|diagnosis|problem|issue)\\s*[:\\-]?\\s*(.+)")
        val medicineRegex = Regex("(?i)(rx|medicine|drug|tab|cap|syr)\\s*[:\\-]?\\s*(.+)")
        val dosageRegex = Regex("(?i)(\\d\\s*-\\s*\\d\\s*-\\s*\\d)")
        val daysRegex = Regex("(?i)(for\\s+)?(\\d+)\\s*days?")

        for (line in lines) {
            if (patientName == null) {
                val match = nameRegex.find(line)
                if (match != null) {
                    val name = match.groupValues[2].trim()
                    if (name.isNotEmpty() && name.length < 30) {
                        patientName = name
                    }
                }
            }
            if (problem == null) {
                val match = problemRegex.find(line)
                if (match != null) problem = match.groupValues[2].trim()
            }
            if (medicine == null) {
                val match = medicineRegex.find(line)
                if (match != null) medicine = match.groupValues[2].trim()
            }
            if (dosage == null) {
                val match = dosageRegex.find(line)
                if (match != null) dosage = match.groupValues[1].replace("\\s".toRegex(), "")
            }
            if (days == null) {
                val match = daysRegex.find(line)
                if (match != null) days = match.groupValues[2].trim()
            }
        }

        return ParsedPrescription(patientName, problem, medicine, dosage, days)
    }
}
