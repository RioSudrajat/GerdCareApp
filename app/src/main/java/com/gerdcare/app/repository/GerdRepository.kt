package com.gerdcare.app.repository

import com.gerdcare.app.database.AppDatabase
import com.gerdcare.app.database.entities.ReminderEntity
import com.gerdcare.app.database.entities.SymptomLogEntity
import com.gerdcare.app.database.entities.WaterLogEntity
import com.gerdcare.app.models.Reminder
import com.gerdcare.app.models.SymptomLog
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class GerdRepository(private val database: AppDatabase) {

    // Reminders
    suspend fun getAllReminders(): List<Reminder> = withContext(Dispatchers.IO) {
        database.reminderDao().getAllReminders().map { it.toDomainModel() }
    }

    suspend fun addReminder(reminder: Reminder) = withContext(Dispatchers.IO) {
        database.reminderDao().insertReminder(ReminderEntity.fromDomainModel(reminder))
    }

    suspend fun updateReminder(reminder: Reminder) = withContext(Dispatchers.IO) {
        database.reminderDao().insertReminder(ReminderEntity.fromDomainModel(reminder))
    }

    suspend fun deleteReminder(reminder: Reminder) = withContext(Dispatchers.IO) {
        database.reminderDao().deleteReminder(ReminderEntity.fromDomainModel(reminder))
    }
    
    suspend fun getReminderById(id: String): Reminder? = withContext(Dispatchers.IO) {
        database.reminderDao().getReminderById(id)?.toDomainModel()
    }

    // Symptom Logs
    suspend fun addSymptomLog(log: SymptomLog) = withContext(Dispatchers.IO) {
        database.logDao().insertSymptomLog(SymptomLogEntity.fromDomainModel(log))
    }
    
    suspend fun getSymptomLogsByDate(start: Long, end: Long): List<SymptomLog> = withContext(Dispatchers.IO) {
        database.logDao().getSymptomLogsByDateRange(start, end).map { it.toDomainModel() }
    }

    // Water Logs
    suspend fun saveWaterLog(date: String, count: Int) = withContext(Dispatchers.IO) {
        database.logDao().insertWaterLog(WaterLogEntity(date, count))
    }

    suspend fun getWaterLog(date: String): Int = withContext(Dispatchers.IO) {
        database.logDao().getWaterLogByDate(date)?.count ?: 0
    }
    
    suspend fun getLast7DaysWaterLogs(): List<WaterLogEntity> = withContext(Dispatchers.IO) {
        database.logDao().getLast7DaysWaterLogs()
    }
    
    suspend fun getAllWaterLogs(): List<WaterLogEntity> = withContext(Dispatchers.IO) {
        database.logDao().getAllWaterLogs()
    }

    suspend fun getAllSymptomLogs(): List<SymptomLog> = withContext(Dispatchers.IO) {
         database.logDao().getAllSymptomLogs().map { it.toDomainModel() }
    }

    suspend fun deleteWaterLog(date: String) = withContext(Dispatchers.IO) {
        database.logDao().deleteWaterLogByDate(date)
    }

    suspend fun deleteSymptomLog(id: String) = withContext(Dispatchers.IO) {
        database.logDao().deleteSymptomLogById(id)
    }
}
