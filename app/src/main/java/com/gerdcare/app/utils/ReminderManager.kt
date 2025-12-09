package com.gerdcare.app.utils

import android.content.Context
import android.content.SharedPreferences
import com.gerdcare.app.models.Reminder
import com.gerdcare.app.models.MealLog
import com.gerdcare.app.models.SymptomLog
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import java.text.SimpleDateFormat
import java.util.*

import com.gerdcare.app.database.AppDatabase
import com.gerdcare.app.repository.GerdRepository
import kotlinx.coroutines.runBlocking

class ReminderManager(context: Context) {

    private val sharedPreferences: SharedPreferences =
        context.getSharedPreferences("GERDCarePrefs", Context.MODE_PRIVATE)
    private val gson = Gson()
    private val scheduler = com.gerdcare.app.services.ReminderScheduler(context)
    private val repository: GerdRepository

    init {
        val database = AppDatabase.getDatabase(context)
        repository = GerdRepository(database)
    }

    companion object {
        private const val KEY_REMINDERS = "mealReminders"
        private const val KEY_SHOWN_NOTIFICATIONS = "shownNotifications"
        private const val KEY_MEAL_LOG = "mealLog"
        private const val KEY_SYMPTOM_LOG = "symptomLog"
        private const val KEY_WATER_LOG = "waterLog"
    }

    suspend fun saveWaterIntake(count: Int) {
        val today = getTodayKey()
        repository.saveWaterLog(today, count)
    }

    suspend fun getWaterIntake(): Int {
        val today = getTodayKey()
        return repository.getWaterLog(today)
    }

    suspend fun saveSymptomLog(severity: Int) {
        val log = SymptomLog(
            id = System.currentTimeMillis().toString(),
            timestamp = System.currentTimeMillis(),
            severity = severity
        )
        repository.addSymptomLog(log)
    }

    suspend fun getTodaySymptomLogs(): List<SymptomLog> {
        val startOfDay = getStartOfDay()
        val endOfDay = getEndOfDay()
        return repository.getSymptomLogsByDate(startOfDay, endOfDay)
    }
    
    private fun getStartOfDay(): Long {
        val calendar = Calendar.getInstance()
        calendar.set(Calendar.HOUR_OF_DAY, 0)
        calendar.set(Calendar.MINUTE, 0)
        calendar.set(Calendar.SECOND, 0)
        calendar.set(Calendar.MILLISECOND, 0)
        return calendar.timeInMillis
    }

    private fun getEndOfDay(): Long {
         val calendar = Calendar.getInstance()
        calendar.set(Calendar.HOUR_OF_DAY, 23)
        calendar.set(Calendar.MINUTE, 59)
        calendar.set(Calendar.SECOND, 59)
        calendar.set(Calendar.MILLISECOND, 999)
        return calendar.timeInMillis
    }

    suspend fun getReminders(): List<Reminder> {
        val reminders = repository.getAllReminders()
        return if (reminders.isEmpty()) {
            val defaults = getDefaultReminders()
            // Seed DB
            defaults.forEach { repository.addReminder(it) }
            defaults
        } else {
            reminders
        }
    }

    suspend fun addReminder(reminder: Reminder) {
        repository.addReminder(reminder)
        
        if (reminder.enabled) {
            scheduler.scheduleReminder(reminder)
        }
    }

    suspend fun updateReminder(updatedReminder: Reminder) {
        repository.updateReminder(updatedReminder)
        
        scheduler.cancelReminder(updatedReminder)
        if (updatedReminder.enabled) {
            scheduler.scheduleReminder(updatedReminder)
        }
    }

    suspend fun deleteReminder(id: String) {
        val reminder = repository.getReminderById(id)
        if (reminder != null) {
            repository.deleteReminder(reminder)
            scheduler.cancelReminder(reminder)
        }
    }

    suspend fun toggleReminderEnabled(id: String) {
        val reminder = repository.getReminderById(id)
        if (reminder != null) {
             val newReminder = reminder.copy(enabled = !reminder.enabled)
             repository.updateReminder(newReminder)
             
             if (newReminder.enabled) {
                scheduler.scheduleReminder(newReminder)
            } else {
                scheduler.cancelReminder(newReminder)
            }
        }
    }

    suspend fun getNextReminder(): Reminder? {
        val reminders = getReminders().filter { it.enabled }
        if (reminders.isEmpty()) return null

        val calendar = Calendar.getInstance()
        val currentMinutes = calendar.get(Calendar.HOUR_OF_DAY) * 60 +
                calendar.get(Calendar.MINUTE)

        var nextReminder: Reminder? = null
        var minDiff = Int.MAX_VALUE

        reminders.forEach { reminder ->
            val timeParts = reminder.time.split(":")
            val reminderMinutes = timeParts[0].toInt() * 60 + timeParts[1].toInt()
            var diff = reminderMinutes - currentMinutes

            if (diff < 0) {
                diff += 24 * 60 // Next day
            }

            if (diff < minDiff) {
                minDiff = diff
                nextReminder = reminder
            }
        }

        return nextReminder
    }

    suspend fun getCountdownToNextMeal(): String? {
        val nextReminder = getNextReminder() ?: return null

        val calendar = Calendar.getInstance()
        val currentMinutes = calendar.get(Calendar.HOUR_OF_DAY) * 60 +
                calendar.get(Calendar.MINUTE)

        val timeParts = nextReminder.time.split(":")
        val reminderMinutes = timeParts[0].toInt() * 60 + timeParts[1].toInt()
        var diff = reminderMinutes - currentMinutes

        if (diff < 0) {
            diff += 24 * 60
        }

        val hours = diff / 60
        val minutes = diff % 60

        return if (hours > 0) {
            "$hours jam $minutes menit"
        } else {
            "$minutes menit"
        }
    }

    fun markNotificationAsShown(reminderId: String, time: String) {
        val today = getTodayKey()
        val shownKey = "${KEY_SHOWN_NOTIFICATIONS}_$today"
        val shown = getShownNotifications(shownKey).toMutableList()
        val notificationKey = "${reminderId}_$time"

        if (!shown.contains(notificationKey)) {
            shown.add(notificationKey)
            val json = gson.toJson(shown)
            sharedPreferences.edit().putString(shownKey, json).apply()
        }
    }

    fun isNotificationShown(reminderId: String, time: String): Boolean {
        val today = getTodayKey()
        val shownKey = "${KEY_SHOWN_NOTIFICATIONS}_$today"
        val shown = getShownNotifications(shownKey)
        val notificationKey = "${reminderId}_$time"
        return shown.contains(notificationKey)
    }

    private fun getShownNotifications(key: String): List<String> {
        val json = sharedPreferences.getString(key, null)
        return if (json != null) {
            val type = object : TypeToken<List<String>>() {}.type
            gson.fromJson(json, type)
        } else {
            emptyList()
        }
    }

    fun logMeal(reminder: Reminder) {
        val today = getTodayKey()
        val logKey = "${KEY_MEAL_LOG}_$today"
        val logs = getMealLogs(logKey).toMutableList()

        val mealLog = MealLog(
            id = reminder.id,
            name = reminder.name,
            time = reminder.time,
            completedAt = System.currentTimeMillis()
        )

        logs.add(mealLog)
        val json = gson.toJson(logs)
        sharedPreferences.edit().putString(logKey, json).apply()
    }

    private fun getMealLogs(key: String): List<MealLog> {
        val json = sharedPreferences.getString(key, null)
        return if (json != null) {
            val type = object : TypeToken<List<MealLog>>() {}.type
            gson.fromJson(json, type)
        } else {
            emptyList()
        }
    }

    private fun getTodayKey(): String {
        val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
        return sdf.format(Date())
    }

    private fun getDefaultReminders(): List<Reminder> {
        return listOf(
            Reminder("1", "Sarapan", "07:00", true),
            Reminder("2", "Snack Pagi", "10:00", false),
            Reminder("3", "Makan Siang", "12:30", true),
            Reminder("4", "Snack Sore", "15:30", false),
            Reminder("5", "Makan Malam", "18:30", true)
        )
    }
}