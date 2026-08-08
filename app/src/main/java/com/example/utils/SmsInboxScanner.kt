package com.example.utils

import android.content.Context
import android.net.Uri
import com.example.data.local.WaferDatabase
import com.example.data.remote.FirestoreSyncManager
import com.google.firebase.auth.FirebaseAuth
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlin.math.abs

object SmsInboxScanner {

    suspend fun scanAndImportBankSms(context: Context): Int = withContext(Dispatchers.IO) {
        var importedCount = 0
        try {
            val contentResolver = context.contentResolver
            val inboxUri = Uri.parse("content://sms/inbox")
            val cursor = contentResolver.query(
                inboxUri,
                arrayOf("address", "body", "date"),
                null,
                null,
                "date DESC"
            )

            val db = WaferDatabase.getDatabase(context)
            val calendar = java.util.Calendar.getInstance().apply {
                set(java.util.Calendar.DAY_OF_MONTH, 1)
                set(java.util.Calendar.HOUR_OF_DAY, 0)
                set(java.util.Calendar.MINUTE, 0)
                set(java.util.Calendar.SECOND, 0)
                set(java.util.Calendar.MILLISECOND, 0)
            }
            val minAllowedDate = calendar.timeInMillis

            val recentTx = db.waferDao().getRecentTransactionsList()
            val currentUser = try {
                FirebaseAuth.getInstance().currentUser
            } catch (_: Exception) {
                null
            }

            cursor?.use { c ->
                val addressIdx = c.getColumnIndex("address")
                val bodyIdx = c.getColumnIndex("body")
                val dateIdx = c.getColumnIndex("date")

                while (c.moveToNext()) {
                    val date = if (dateIdx >= 0) c.getLong(dateIdx) else System.currentTimeMillis()
                    
                    // App Install Date Boundary: ignore older SMS before install date
                    if (date < minAllowedDate) {
                        break // Cursor is ordered date DESC, so all subsequent messages are older
                    }

                    val address = if (addressIdx >= 0) c.getString(addressIdx) ?: "" else ""
                    val body = if (bodyIdx >= 0) c.getString(bodyIdx) ?: "" else ""

                    val parsed = BankSmsParser.parseMessage(body, address, date)
                    if (parsed != null) {
                        // Check if a similar transaction was already imported (same amount & date within 60s)
                        val isDuplicate = recentTx.any { existing ->
                            existing.amount == parsed.amount && abs(existing.dateEpochMs - parsed.dateEpochMs) < 60000L
                        }

                        if (!isDuplicate) {
                            val entity = BankSmsParser.toTransactionEntity(parsed)
                            val insertedId = db.waferDao().insertTransaction(entity)
                            if (insertedId > 0) {
                                importedCount++
                                if (currentUser != null) {
                                    FirestoreSyncManager.uploadTransaction(currentUser.uid, entity.copy(id = insertedId))
                                }
                            }
                        }
                    }
                }
            }
        } catch (_: Exception) {
            // Silently handle exceptions
        }
        return@withContext importedCount
    }
}

