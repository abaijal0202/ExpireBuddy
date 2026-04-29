package com.expirebuddy.app.data.local.database

import androidx.room.Database
import androidx.room.RoomDatabase
import com.expirebuddy.app.data.local.dao.MedicineDao
import com.expirebuddy.app.data.local.entity.MedicineEntity

@Database(
    entities = [MedicineEntity::class],
    version = 2,
    exportSchema = false,
)
@androidx.room.TypeConverters(Converters::class)
abstract class ExpireBuddyDatabase : RoomDatabase() {
    abstract fun medicineDao(): MedicineDao
}
