package com.expirebuddy.app.domain.usecase

import com.expirebuddy.app.data.repository.MedicineRepository
import com.expirebuddy.app.util.AlarmScheduler
import javax.inject.Inject

class DeleteMedicineUseCase @Inject constructor(
    private val repository: MedicineRepository,
    private val alarmScheduler: AlarmScheduler,
) {
    suspend operator fun invoke(id: Long) {
        val medicine = repository.getById(id)
        repository.delete(id)
        if (medicine != null) {
            alarmScheduler.cancelMedicineAlarms(medicine)
        }
    }
}
