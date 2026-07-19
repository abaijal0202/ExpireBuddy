package com.expirebuddy.app.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "prescriptions")
data class PrescriptionEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val patientName: String? = null,
    val problem: String? = null,
    val medicine: String? = null,
    val dosage: String? = null,
    val days: String? = null,
    val createdAt: Long = System.currentTimeMillis(),
)
