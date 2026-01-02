package com.deepguardlite.data.db

import androidx.room.Database
import androidx.room.RoomDatabase

@Database(
    entities = [ForensicReport::class],
    version = 1,
    exportSchema = false
)
abstract class DeepGuardDatabase : RoomDatabase() {
    abstract fun forensicReportDao(): ForensicReportDao
}
