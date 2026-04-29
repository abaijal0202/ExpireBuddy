package com.expirebuddy.app.presentation.prescription

import androidx.lifecycle.ViewModel
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject

data class ParsedPrescription(
    val patientName: String? = null,
    val problem: String? = null,
    val medicine: String? = null,
    val dosage: String? = null,
    val days: String? = null
)

@HiltViewModel
class AddPrescriptionViewModel @Inject constructor() : ViewModel() {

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
