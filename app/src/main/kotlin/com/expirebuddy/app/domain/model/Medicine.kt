package com.expirebuddy.app.domain.model

data class Medicine(
    val id: Long = 0,
    val name: String,
    val brand: String = "",
    val batchNumber: String = "",
    val expiryDateMillis: Long,
    val mfgDateMillis: Long? = null,
    val quantity: Int = 1,
    val unit: String = "tablets",
    val patientName: String? = null,
    val dosageDetails: String? = null,
    val prescriptionUri: String? = null,
    val reminderTimes: List<String> = emptyList(),
    val isActive: Boolean = true,
    val createdAtMillis: Long = System.currentTimeMillis(),
)
