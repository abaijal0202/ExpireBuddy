package com.expirebuddy.app.di

import android.content.Context
import androidx.room.Room
import com.expirebuddy.app.data.local.dao.MedicineDao
import com.expirebuddy.app.data.local.dao.PrescriptionDao
import com.expirebuddy.app.data.local.database.ALL_MIGRATIONS
import com.expirebuddy.app.data.local.database.ExpireBuddyDatabase
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {
    @Provides
    @Singleton
    fun provideDatabase(@ApplicationContext context: Context): ExpireBuddyDatabase =
        Room.databaseBuilder(context, ExpireBuddyDatabase::class.java, "expire_buddy_db")
            .addMigrations(*ALL_MIGRATIONS)
            .build()

    @Provides
    @Singleton
    fun provideMedicineDao(db: ExpireBuddyDatabase): MedicineDao = db.medicineDao()

    @Provides
    @Singleton
    fun providePrescriptionDao(db: ExpireBuddyDatabase): PrescriptionDao = db.prescriptionDao()
}
