package com.expirebuddy.app.data.local.database

import androidx.room.Database
import androidx.room.RoomDatabase
import com.expirebuddy.app.data.local.dao.MedicineDao
import com.expirebuddy.app.data.local.dao.PrescriptionDao
import com.expirebuddy.app.data.local.entity.MedicineEntity
import com.expirebuddy.app.data.local.entity.PrescriptionEntity

@Database(
    entities = [MedicineEntity::class, PrescriptionEntity::class],
    version = 3,
    exportSchema = true,
)
@androidx.room.TypeConverters(Converters::class)
abstract class ExpireBuddyDatabase : RoomDatabase() {
    abstract fun medicineDao(): MedicineDao
    abstract fun prescriptionDao(): PrescriptionDao
}
