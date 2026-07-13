package com.expirebuddy.app.data.repository

import com.expirebuddy.app.data.local.dao.MedicineDao
import com.expirebuddy.app.data.mapper.toDomain
import com.expirebuddy.app.data.mapper.toEntity
import com.expirebuddy.app.domain.model.Medicine
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class MedicineRepositoryImpl @Inject constructor(
    private val medicineDao: MedicineDao,
) : MedicineRepository {
    override fun observeMedicines(): Flow<List<Medicine>> =
        medicineDao.observeMedicines().map { list -> list.map { it.toDomain() } }

    override suspend fun addOrUpdate(medicine: Medicine): Long =
        medicineDao.insert(medicine.toEntity())

    override suspend fun delete(id: Long) {
        medicineDao.deleteById(id)
    }

    override suspend fun getById(id: Long): Medicine? = medicineDao.getById(id)?.toDomain()
}
