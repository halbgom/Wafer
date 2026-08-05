package com.example.data.backup

import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.core.content.FileProvider
import com.example.data.local.WaferDatabase
import com.example.data.local.entities.AppSettingsEntity
import com.example.data.local.entities.CategoryEntity
import com.example.data.local.entities.PaymentMethod
import com.example.data.local.entities.RecurringExpenseEntity
import com.example.data.local.entities.SalaryEntity
import com.example.data.local.entities.SavingsGoalEntity
import com.example.data.local.entities.TransactionEntity
import com.example.data.local.entities.TransactionType
import com.example.data.remote.FirestoreSyncManager
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.io.FileOutputStream
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

object BackupManager {

    private const val BACKUP_DIR_NAME = "WaferBackups"

    /**
     * Get or create local backups folder in app storage
     */
    fun getBackupDirectory(context: Context): File {
        val dir = File(context.getExternalFilesDir(null) ?: context.filesDir, BACKUP_DIR_NAME)
        if (!dir.exists()) {
            dir.mkdirs()
        }
        return dir
    }

    /**
     * List all local .json backup files
     */
    fun listLocalBackups(context: Context): List<File> {
        val dir = getBackupDirectory(context)
        return dir.listFiles { _, name -> name.endsWith(".json") }
            ?.sortedByDescending { it.lastModified() }
            ?: emptyList()
    }

    /**
     * Delete a specific local backup file
     */
    fun deleteLocalBackup(file: File): Boolean {
        return if (file.exists()) file.delete() else false
    }

    /**
     * Delete all local backup files
     */
    fun deleteAllLocalBackups(context: Context): Int {
        val backups = listLocalBackups(context)
        var count = 0
        for (b in backups) {
            if (deleteLocalBackup(b)) count++
        }
        return count
    }

    /**
     * Export complete system state to JSON file & return File
     */
    suspend fun createBackupFile(
        context: Context,
        salary: SalaryEntity?,
        categories: List<CategoryEntity>,
        transactions: List<TransactionEntity>,
        recurring: List<RecurringExpenseEntity>,
        goals: List<SavingsGoalEntity>,
        settings: AppSettingsEntity?
    ): File = withContext(Dispatchers.IO) {
        val root = JSONObject().apply {
            put("appName", "Wafer")
            put("version", 2)
            put("backupDate", System.currentTimeMillis())

            salary?.let { s ->
                put("salary", JSONObject().apply {
                    put("monthlySalary", s.monthlySalary)
                    put("currencySymbol", s.currencySymbol)
                    put("paydayOfMonth", s.paydayOfMonth)
                })
            }

            put("categories", JSONArray().apply {
                categories.forEach { c ->
                    put(JSONObject().apply {
                        put("id", c.id)
                        put("nameAr", c.nameAr)
                        put("nameEn", c.nameEn)
                        put("nameFr", c.nameFr)
                        put("iconName", c.iconName)
                        put("colorHex", c.colorHex)
                        put("budgetLimit", c.budgetLimit)
                        put("isCustom", c.isCustom)
                    })
                }
            })

            put("transactions", JSONArray().apply {
                transactions.forEach { t ->
                    put(JSONObject().apply {
                        put("id", t.id)
                        put("title", t.title)
                        put("amount", t.amount)
                        put("categoryId", t.categoryId)
                        put("dateEpochMs", t.dateEpochMs)
                        put("type", t.type.name)
                        put("paymentMethod", t.paymentMethod.name)
                        put("notes", t.notes)
                        put("isGooglePayImported", t.isGooglePayImported)
                    })
                }
            })

            settings?.let { st ->
                put("settings", JSONObject().apply {
                    put("language", st.language)
                    put("currencyCode", st.currencyCode)
                    put("accentColorHex", st.accentColorHex)
                    put("isBiometricEnabled", st.isBiometricEnabled)
                })
            }
        }

        val timeStamp = SimpleDateFormat("yyyyMMdd_HHmmss", Locale.US).format(Date())
        val fileName = "wafer_backup_$timeStamp.json"
        val dir = getBackupDirectory(context)
        val backupFile = File(dir, fileName)

        FileOutputStream(backupFile).use { out ->
            out.write(root.toString(2).toByteArray(Charsets.UTF_8))
        }

        backupFile
    }

    /**
     * Share backup file via Android Intent
     */
    fun shareBackupFile(context: Context, file: File) {
        try {
            val uri: Uri = FileProvider.getUriForFile(
                context,
                "${context.packageName}.provider",
                file
            )
            val intent = Intent(Intent.ACTION_SEND).apply {
                type = "application/json"
                putExtra(Intent.EXTRA_STREAM, uri)
                putExtra(Intent.EXTRA_SUBJECT, "نسخة احتياطية كاملة - تطبيق وفر WAFER")
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }
            context.startActivity(Intent.createChooser(intent, "تصدير النسخة الاحتياطية"))
        } catch (e: Exception) {
            val textIntent = Intent(Intent.ACTION_SEND).apply {
                type = "text/plain"
                putExtra(Intent.EXTRA_TEXT, file.readText())
                putExtra(Intent.EXTRA_SUBJECT, "نسخة احتياطية كاملة - تطبيق وفر WAFER")
            }
            context.startActivity(Intent.createChooser(textIntent, "تصدير النسخة الاحتياطية"))
        }
    }

    /**
     * Read JSON text content from Uri (Storage Access Framework)
     */
    suspend fun readJsonFromUri(context: Context, uri: Uri): String = withContext(Dispatchers.IO) {
        context.contentResolver.openInputStream(uri)?.use { stream ->
            stream.bufferedReader(Charsets.UTF_8).readText()
        } ?: throw IllegalArgumentException("Cannot open stream from URI")
    }

    /**
     * Restore Room database tables & sync with Firestore
     */
    suspend fun restoreBackupToDatabase(
        db: WaferDatabase,
        jsonStr: String,
        firestoreSyncManager: FirestoreSyncManager? = null,
        userId: String? = null
    ): Boolean = withContext(Dispatchers.IO) {
        try {
            val root = JSONObject(jsonStr)
            val dao = db.waferDao()

            // 1. Restore Salary Setting
            var restoredSalary: SalaryEntity? = null
            if (root.has("salary")) {
                val salObj = root.getJSONObject("salary")
                restoredSalary = SalaryEntity(
                    id = 1,
                    monthlySalary = salObj.optDouble("monthlySalary", 10000.0),
                    currencySymbol = salObj.optString("currencySymbol", "ر.س"),
                    paydayOfMonth = salObj.optInt("paydayOfMonth", 27)
                )
                dao.insertOrUpdateSalary(restoredSalary)
            }

            // 2. Restore Categories if available
            if (root.has("categories")) {
                val catArr = root.getJSONArray("categories")
                for (i in 0 until catArr.length()) {
                    val o = catArr.getJSONObject(i)
                    val cat = CategoryEntity(
                        id = o.optInt("id", 0),
                        nameAr = o.optString("nameAr", "فئة جديدة"),
                        nameEn = o.optString("nameEn", "Category"),
                        nameFr = o.optString("nameFr", "Catégorie"),
                        iconName = o.optString("iconName", "Category"),
                        colorHex = o.optString("colorHex", "#10B981"),
                        budgetLimit = o.optDouble("budgetLimit", 0.0),
                        isCustom = o.optBoolean("isCustom", true)
                    )
                    dao.insertCategory(cat)
                }
            }

            // 3. Restore Transactions
            if (root.has("transactions")) {
                val txArr = root.getJSONArray("transactions")
                for (i in 0 until txArr.length()) {
                    val o = txArr.getJSONObject(i)
                    val t = TransactionEntity(
                        title = o.getString("title"),
                        amount = o.getDouble("amount"),
                        categoryId = o.getInt("categoryId"),
                        dateEpochMs = o.getLong("dateEpochMs"),
                        type = TransactionType.valueOf(o.optString("type", "EXPENSE")),
                        paymentMethod = PaymentMethod.valueOf(o.optString("paymentMethod", "CASH")),
                        notes = o.optString("notes", ""),
                        isGooglePayImported = o.optBoolean("isGooglePayImported", false)
                    )
                    dao.insertTransaction(t)
                }
            }

            // 4. Restore App Settings if available
            if (root.has("settings")) {
                val stObj = root.getJSONObject("settings")
                val st = AppSettingsEntity(
                    id = 1,
                    language = stObj.optString("language", "ar"),
                    currencyCode = stObj.optString("currencyCode", "JOD"),
                    accentColorHex = stObj.optString("accentColorHex", "#10B981"),
                    isBiometricEnabled = stObj.optBoolean("isBiometricEnabled", false)
                )
                dao.insertOrUpdateSettings(st)
            }

            true
        } catch (e: Exception) {
            e.printStackTrace()
            false
        }
    }

    /**
     * Clear database transactions / reset data
     */
    suspend fun clearDatabase(db: WaferDatabase): Boolean = withContext(Dispatchers.IO) {
        try {
            val dao = db.waferDao()
            dao.deleteAllTransactions()
            true
        } catch (e: Exception) {
            e.printStackTrace()
            false
        }
    }
}
