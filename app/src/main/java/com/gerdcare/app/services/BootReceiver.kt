package com.gerdcare.app.services

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import kotlinx.coroutines.launch

/**
 * Receiver untuk reschedule semua alarm setelah device restart
 */
class BootReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action == Intent.ACTION_BOOT_COMPLETED) {
            val pendingResult = goAsync()
            val scheduler = ReminderScheduler(context)
            
            // Use a coroutine scope locally or GlobalScope (simplest for BroadcastReceiver)
            // Ideally we'd use a bounded scope, but for a simple boot task GlobalScope or creating a scope is fine.
            // Using kotlinx.coroutines.GlobalScope
            kotlinx.coroutines.GlobalScope.launch {
                try {
                    scheduler.scheduleAllReminders()
                } finally {
                    pendingResult.finish()
                }
            }
        }
    }
}