package com.example.receiver

import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.os.Build
import android.provider.Telephony
import androidx.core.app.NotificationCompat
import com.example.data.local.WaferDatabase
import com.example.data.remote.FirestoreSyncManager
import com.example.utils.BankSmsParser
import com.google.firebase.auth.FirebaseAuth
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class BankSmsReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action == Telephony.Sms.Intents.SMS_RECEIVED_ACTION) {
            val messages = Telephony.Sms.Intents.getMessagesFromIntent(intent)
            if (messages.isEmpty()) return

            val sb = StringBuilder()
            var sender = ""
            var timestamp = System.currentTimeMillis()

            for (msg in messages) {
                sb.append(msg.messageBody)
                if (sender.isBlank()) sender = msg.originatingAddress ?: ""
                timestamp = msg.timestampMillis
            }

            val fullBody = sb.toString()
            val parsedTx = BankSmsParser.parseMessage(fullBody, sender, timestamp) ?: return

            val pendingResult = goAsync()
            CoroutineScope(Dispatchers.IO).launch {
                try {
                    val db = WaferDatabase.getDatabase(context)
                    val salarySetting = db.waferDao().getSalarySettingOneShot()
                    val payday = salarySetting?.paydayOfMonth ?: 27
                    val activeCycle = com.example.utils.SalaryCycleUtils.getSalaryCycle(payday = payday, offsetMonths = 0)

                    // 1. Enforce active salary cycle range (from start of active salary cycle to current day)
                    val now = System.currentTimeMillis()
                    if (timestamp < activeCycle.startDateMs || timestamp > now) {
                        return@launch
                    }

                    // 2. Prevent duplicate transaction insertion
                    val recentTx = db.waferDao().getRecentTransactionsList()
                    if (BankSmsParser.isDuplicateTransaction(recentTx, parsedTx)) {
                        return@launch
                    }

                    val entity = BankSmsParser.toTransactionEntity(parsedTx)
                    val insertedId = db.waferDao().insertTransaction(entity)

                    // Sync with Firestore if logged in
                    val currentUser = try {
                        FirebaseAuth.getInstance().currentUser
                    } catch (_: Exception) {
                        null
                    }
                    if (currentUser != null) {
                        FirestoreSyncManager.uploadTransaction(currentUser.uid, entity.copy(id = insertedId))
                    }

                    // Show Heads-Up Notification
                    showNotification(
                        context,
                        "تم تسجيل مصروف جديد تلقائياً 💳",
                        "${parsedTx.title}: ${parsedTx.amount} (${parsedTx.merchant})"
                    )
                } catch (_: Exception) {
                    // Silently handle exception
                } finally {
                    pendingResult.finish()
                }
            }
        }
    }

    private fun showNotification(context: Context, title: String, content: String) {
        val channelId = "bank_sms_channel"
        val notificationManager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                channelId,
                "إشعارات الرسائل البنكية",
                NotificationManager.IMPORTANCE_HIGH
            )
            notificationManager.createNotificationChannel(channel)
        }

        val notification = NotificationCompat.Builder(context, channelId)
            .setSmallIcon(android.R.drawable.ic_dialog_info)
            .setContentTitle(title)
            .setContentText(content)
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setAutoCancel(true)
            .build()

        notificationManager.notify((System.currentTimeMillis() % 10000).toInt(), notification)
    }
}
