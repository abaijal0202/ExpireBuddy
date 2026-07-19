package com.expirebuddy.app.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "medicines")
data class MedicineEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val brand: String = "",
    val batchNumber: String = "",
    val expiryDate: Long,
    val mfgDate: Long? = null,
    val quantity: Int = 1,
    val unit: String = "tablets",
    val patientName: String? = null,
    val dosageDetails: String? = null,
    val prescriptionUri: String? = null,
    val reminderTimes: List<String> = emptyList(),
    val isActive: Boolean = true,
    val createdAt: Long = System.currentTimeMillis(),
)
