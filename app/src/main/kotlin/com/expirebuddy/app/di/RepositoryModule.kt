package com.expirebuddy.app.di

import com.expirebuddy.app.data.repository.MedicineRepository
import com.expirebuddy.app.data.repository.MedicineRepositoryImpl
import com.expirebuddy.app.data.repository.PrescriptionRepository
import com.expirebuddy.app.data.repository.PrescriptionRepositoryImpl
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class RepositoryModule {
    @Binds
    @Singleton
    abstract fun bindMedicineRepository(impl: MedicineRepositoryImpl): MedicineRepository

    @Binds
    @Singleton
    abstract fun bindPrescriptionRepository(impl: PrescriptionRepositoryImpl): PrescriptionRepository
}
