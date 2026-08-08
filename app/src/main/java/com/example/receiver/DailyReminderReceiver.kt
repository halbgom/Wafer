package com.example.receiver

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.example.data.local.WaferDatabase
import com.example.utils.NotificationUtils
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class DailyReminderReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {
        val action = intent.action

        if (Intent.ACTION_BOOT_COMPLETED == action) {
            // Re-schedule alarm if enabled in app settings upon system boot
            val pendingResult = goAsync()
            CoroutineScope(Dispatchers.IO).launch {
                try {
                    val db = WaferDatabase.getDatabase(context)
                    val settings = db.waferDao().getAppSettingsOneShot()
                    if (settings?.isDailyNotificationEnabled == true) {
                        NotificationUtils.scheduleDailyReminder(
                            context,
                            settings.notificationTimeHour,
                            settings.notificationTimeMinute
                        )
                    }
                } catch (_: Exception) {
                } finally {
                    pendingResult.finish()
                }
            }
        } else {
            // Trigger daily reminder notification
            NotificationUtils.sendReminderNotification(context)
        }
    }
}
