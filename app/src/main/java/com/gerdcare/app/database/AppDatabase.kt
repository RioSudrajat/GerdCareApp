package com.gerdcare.app.database

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.gerdcare.app.database.dao.LogDao
import com.gerdcare.app.database.dao.ReminderDao
import com.gerdcare.app.database.entities.ReminderEntity
import com.gerdcare.app.database.entities.SymptomLogEntity
import com.gerdcare.app.database.entities.WaterLogEntity

@Database(
    entities = [ReminderEntity::class, SymptomLogEntity::class, WaterLogEntity::class],
    version = 1,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun reminderDao(): ReminderDao
    abstract fun logDao(): LogDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getDatabase(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "gerdcare_database"
                ).build()
                INSTANCE = instance
                instance
            }
        }
    }
}
