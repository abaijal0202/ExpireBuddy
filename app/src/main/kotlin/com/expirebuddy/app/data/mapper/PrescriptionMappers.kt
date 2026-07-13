package com.expirebuddy.app.data.mapper

import com.expirebuddy.app.data.local.entity.PrescriptionEntity
import com.expirebuddy.app.domain.model.Prescription

fun PrescriptionEntity.toDomain(): Prescription =
    Prescription(
        id = id,
        patientName = patientName,
        problem = problem,
        medicine = medicine,
        dosage = dosage,
        days = days,
        createdAtMillis = createdAt,
    )

fun Prescription.toEntity(): PrescriptionEntity =
    PrescriptionEntity(
        id = id,
        patientName = patientName,
        problem = problem,
        medicine = medicine,
        dosage = dosage,
        days = days,
        createdAt = createdAtMillis,
    )
