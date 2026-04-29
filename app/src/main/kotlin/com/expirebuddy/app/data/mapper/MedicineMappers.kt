package com.expirebuddy.app.data.mapper

import com.expirebuddy.app.data.local.entity.MedicineEntity
import com.expirebuddy.app.domain.model.Medicine

fun MedicineEntity.toDomain(): Medicine =
    Medicine(
        id = id,
        name = name,
        brand = brand,
        batchNumber = batchNumber,
        expiryDateMillis = expiryDate,
        quantity = quantity,
        unit = unit,
        patientName = patientName,
        dosageDetails = dosageDetails,
        prescriptionUri = prescriptionUri,
        reminderTimes = reminderTimes,
        isActive = isActive,
        createdAtMillis = createdAt,
    )

fun Medicine.toEntity(): MedicineEntity =
    MedicineEntity(
        id = id,
        name = name,
        brand = brand,
        batchNumber = batchNumber,
        expiryDate = expiryDateMillis,
        quantity = quantity,
        unit = unit,
        patientName = patientName,
        dosageDetails = dosageDetails,
        prescriptionUri = prescriptionUri,
        reminderTimes = reminderTimes,
        isActive = isActive,
        createdAt = createdAtMillis,
    )
