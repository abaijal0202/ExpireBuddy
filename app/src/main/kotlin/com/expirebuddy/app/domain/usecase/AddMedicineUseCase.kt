package com.expirebuddy.app.domain.usecase

import com.expirebuddy.app.data.repository.MedicineRepository
import com.expirebuddy.app.domain.model.Medicine
import javax.inject.Inject

import com.expirebuddy.app.util.AlarmScheduler

class AddMedicineUseCase @Inject constructor(
    private val repository: MedicineRepository,
    private val alarmScheduler: AlarmScheduler,
) {
    suspend operator fun invoke(medicine: Medicine): Long {
        val id = repository.addOrUpdate(medicine)
        val medicineWithId = medicine.copy(id = id)
        alarmScheduler.scheduleMedicineAlarms(medicineWithId)
        return id
    }
}
