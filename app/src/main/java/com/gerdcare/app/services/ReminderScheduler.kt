package com.gerdcare.app.services

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import com.gerdcare.app.models.Reminder
import com.gerdcare.app.utils.ReminderManager
import java.util.*

class ReminderScheduler(private val context: Context) {

    private val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
    suspend fun scheduleAllReminders() {
        // Cancel all existing alarms first
        val manager = ReminderManager(context)
        cancelAllReminders(manager)

        // Schedule all enabled reminders
        val reminders = manager.getReminders().filter { it.enabled }
        reminders.forEach { reminder ->
            scheduleReminder(reminder)
        }
    }

    fun scheduleReminder(reminder: Reminder) {
        val timeParts = reminder.time.split(":")
        val hour = timeParts[0].toInt()
        val minute = timeParts[1].toInt()

        val calendar = Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, hour)
            set(Calendar.MINUTE, minute)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)

            // If time has passed today, schedule for tomorrow
            if (timeInMillis <= System.currentTimeMillis()) {
                add(Calendar.DAY_OF_YEAR, 1)
            }
        }

        val intent = Intent(context, ReminderAlarmReceiver::class.java).apply {
            putExtra(ReminderAlarmReceiver.EXTRA_REMINDER_ID, reminder.id)
            putExtra(ReminderAlarmReceiver.EXTRA_REMINDER_NAME, reminder.name)
            putExtra(ReminderAlarmReceiver.EXTRA_REMINDER_TIME, reminder.time)
            addFlags(Intent.FLAG_RECEIVER_FOREGROUND)
        }

        val pendingIntent = PendingIntent.getBroadcast(
            context,
            reminder.id.hashCode(),
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        // Debug: Show confirmation of exact time
        val debugTime = java.text.SimpleDateFormat("HH:mm:ss", Locale.getDefault()).format(calendar.time)
        android.widget.Toast.makeText(context, "Scheduled: $debugTime", android.widget.Toast.LENGTH_SHORT).show()

        // Schedule alarm with high precision using setAlarmClock
        try {
            val alarmClockInfo = AlarmManager.AlarmClockInfo(
                calendar.timeInMillis,
                pendingIntent
            )
            alarmManager.setAlarmClock(alarmClockInfo, pendingIntent)
        } catch (e: SecurityException) {
            e.printStackTrace()
            // Fallback to inexact alarm if permission is denied (solves Lint error)
            alarmManager.set(
                AlarmManager.RTC_WAKEUP,
                calendar.timeInMillis,
                pendingIntent
            )
        } catch (e: Exception) {
            e.printStackTrace()
            // Generic fallback
            alarmManager.set(
                AlarmManager.RTC_WAKEUP,
                calendar.timeInMillis,
                pendingIntent
            )
        }
    }

    fun cancelReminder(reminder: Reminder) {
        val intent = Intent(context, ReminderAlarmReceiver::class.java)
        val pendingIntent = PendingIntent.getBroadcast(
            context,
            reminder.id.hashCode(),
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        alarmManager.cancel(pendingIntent)
    }

    suspend fun cancelAllReminders(manager: ReminderManager? = null) {
        val safeManager = manager ?: ReminderManager(context)
        val reminders = safeManager.getReminders()
        reminders.forEach { reminder ->
            cancelReminder(reminder)
        }
    }
}