package com.expirebuddy.app.data.repository

import com.expirebuddy.app.domain.model.Prescription
import kotlinx.coroutines.flow.Flow

interface PrescriptionRepository {
    fun observePrescriptions(): Flow<List<Prescription>>
    suspend fun add(prescription: Prescription): Long
    suspend fun delete(id: Long)
}
