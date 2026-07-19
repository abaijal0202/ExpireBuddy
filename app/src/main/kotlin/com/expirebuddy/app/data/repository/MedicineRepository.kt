package com.expirebuddy.app.data.repository

import com.expirebuddy.app.domain.model.Medicine
import kotlinx.coroutines.flow.Flow

interface MedicineRepository {
    fun observeMedicines(): Flow<List<Medicine>>
    suspend fun addOrUpdate(medicine: Medicine): Long
    suspend fun delete(id: Long)
    suspend fun getById(id: Long): Medicine?
}
