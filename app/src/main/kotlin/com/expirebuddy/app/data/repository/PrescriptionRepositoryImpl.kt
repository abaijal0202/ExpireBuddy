package com.expirebuddy.app.data.repository

import com.expirebuddy.app.data.local.dao.PrescriptionDao
import com.expirebuddy.app.data.mapper.toDomain
import com.expirebuddy.app.data.mapper.toEntity
import com.expirebuddy.app.domain.model.Prescription
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class PrescriptionRepositoryImpl @Inject constructor(
    private val prescriptionDao: PrescriptionDao,
) : PrescriptionRepository {
    override fun observePrescriptions(): Flow<List<Prescription>> =
        prescriptionDao.observePrescriptions().map { list -> list.map { it.toDomain() } }

    override suspend fun add(prescription: Prescription): Long =
        prescriptionDao.insert(prescription.toEntity())

    override suspend fun delete(id: Long) {
        prescriptionDao.deleteById(id)
    }
}
