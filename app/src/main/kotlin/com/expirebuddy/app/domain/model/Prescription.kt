package com.expirebuddy.app.domain.model

data class Prescription(
    val id: Long = 0,
    val patientName: String? = null,
    val problem: String? = null,
    val medicine: String? = null,
    val dosage: String? = null,
    val days: String? = null,
    val createdAtMillis: Long = System.currentTimeMillis(),
)
