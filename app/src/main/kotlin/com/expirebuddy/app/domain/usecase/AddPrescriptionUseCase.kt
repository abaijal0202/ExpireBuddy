package com.expirebuddy.app.domain.usecase

import com.expirebuddy.app.data.repository.PrescriptionRepository
import com.expirebuddy.app.domain.model.Prescription
import javax.inject.Inject

class AddPrescriptionUseCase @Inject constructor(
    private val repository: PrescriptionRepository,
) {
    suspend operator fun invoke(prescription: Prescription): Long = repository.add(prescription)
}
