package com.expirebuddy.app.domain.usecase

import com.expirebuddy.app.data.repository.PrescriptionRepository
import com.expirebuddy.app.domain.model.Prescription
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class ObservePrescriptionsUseCase @Inject constructor(
    private val repository: PrescriptionRepository,
) {
    operator fun invoke(): Flow<List<Prescription>> = repository.observePrescriptions()
}
