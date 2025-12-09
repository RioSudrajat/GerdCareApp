package com.gerdcare.app.services

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.media.RingtoneManager
import android.os.Build
import androidx.core.app.NotificationCompat
import com.gerdcare.app.MainActivity
import com.gerdcare.app.R
import com.gerdcare.app.utils.ReminderManager

class ReminderAlarmReceiver : BroadcastReceiver() {

    companion object {
        const val CHANNEL_ID = "GERD_CARE_REMINDERS_V2" // Changed to force new channel
        const val CHANNEL_NAME = "Pengingat Waktu Makan"
        const val EXTRA_REMINDER_ID = "reminder_id"
        const val EXTRA_REMINDER_NAME = "reminder_name"
        const val EXTRA_REMINDER_TIME = "reminder_time"
    }

    override fun onReceive(context: Context, intent: Intent) {
        val reminderId = intent.getStringExtra(EXTRA_REMINDER_ID) ?: return
        val reminderName = intent.getStringExtra(EXTRA_REMINDER_NAME) ?: return
        val reminderTime = intent.getStringExtra(EXTRA_REMINDER_TIME) ?: return

        // Acquire WakeLock to ensure processing completes
        val powerManager = context.getSystemService(Context.POWER_SERVICE) as android.os.PowerManager
        val wakeLock = powerManager.newWakeLock(
            android.os.PowerManager.PARTIAL_WAKE_LOCK,
            "GerdCare:AlarmWakeLock"
        )
        wakeLock.acquire(10 * 1000L) // 10 seconds timeout

        try {
            // Debug Toast
            android.widget.Toast.makeText(context, "Alarm Received: $reminderName", android.widget.Toast.LENGTH_SHORT).show()

            val reminderManager = ReminderManager(context)

            // Check if notification already shown today
            if (!reminderManager.isNotificationShown(reminderId, reminderTime)) {
                showNotification(context, reminderName, reminderTime)
                reminderManager.markNotificationAsShown(reminderId, reminderTime)
            }
        } finally {
            if (wakeLock.isHeld) {
                wakeLock.release()
            }
        }
    }

    private fun showNotification(context: Context, reminderName: String, reminderTime: String) {
        val notificationManager = context.getSystemService(Context.NOTIFICATION_SERVICE)
                as NotificationManager

        // Create notification channel for Android O and above
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                CHANNEL_ID,
                CHANNEL_NAME,
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = "Pengingat untuk waktu makan"
                enableVibration(true)
                enableLights(true)
            }
            notificationManager.createNotificationChannel(channel)
        }

        // Create intent to open app
        val intent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        }

        val pendingIntent = PendingIntent.getActivity(
            context,
            0,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        // Build notification
        val notification = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_bell)
            .setContentTitle("Waktunya Makan!")
            .setContentText("$reminderName - $reminderTime")
            .setStyle(
                NotificationCompat.BigTextStyle()
                    .bigText("Waktu untuk $reminderName pada pukul $reminderTime. " +
                            "Ingat untuk makan dengan porsi kecil dan kunyah perlahan untuk mengurangi gejala GERD.")
            )
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setSound(RingtoneManager.getDefaultUri(RingtoneManager.TYPE_NOTIFICATION))
            .setVibrate(longArrayOf(0, 500, 200, 500))
            .setAutoCancel(true)
            .setContentIntent(pendingIntent)
            .build()

        notificationManager.notify(reminderName.hashCode(), notification)
    }
}