package com.example.data.remote

import com.example.data.local.entities.AppSettingsEntity
import com.example.data.local.entities.CategoryEntity
import com.example.data.local.entities.DebtEntity
import com.example.data.local.entities.PaymentMethod
import com.example.data.local.entities.RecurringExpenseEntity
import com.example.data.local.entities.SalaryEntity
import com.example.data.local.entities.SavingsGoalEntity
import com.example.data.local.entities.TransactionEntity
import com.example.data.local.entities.TransactionType
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext

object FirestoreSyncManager {

    private val firestore: FirebaseFirestore?
        get() = try {
            FirebaseFirestore.getInstance()
        } catch (_: Exception) {
            null
        }

    private fun DocumentSnapshot.getDoubleVal(field: String): Double {
        return (get(field) as? Number)?.toDouble() ?: 0.0
    }

    private fun DocumentSnapshot.getLongVal(field: String, default: Long = 0L): Long {
        return (get(field) as? Number)?.toLong() ?: default
    }

    private fun DocumentSnapshot.getIntVal(field: String, default: Int = 0): Int {
        return (get(field) as? Number)?.toInt() ?: default
    }

    suspend fun uploadTransaction(userId: String, transaction: TransactionEntity) = withContext(Dispatchers.IO) {
        val fs = firestore ?: return@withContext
        val docId = if (transaction.id != 0L) transaction.id.toString() else System.currentTimeMillis().toString()
        val data = mapOf(
            "id" to transaction.id,
            "title" to transaction.title,
            "amount" to transaction.amount,
            "categoryId" to transaction.categoryId,
            "dateEpochMs" to transaction.dateEpochMs,
            "type" to transaction.type.name,
            "paymentMethod" to transaction.paymentMethod.name,
            "notes" to transaction.notes,
            "isRecurring" to transaction.isRecurring,
            "isGooglePayImported" to transaction.isGooglePayImported,
            "isSmsAutoImported" to transaction.isSmsAutoImported,
            "isConfirmed" to transaction.isConfirmed
        )
        try {
            fs.collection("users")
                .document(userId)
                .collection("transactions")
                .document(docId)
                .set(data)
                .await()
        } catch (_: Exception) {
            // Silently handle offline/error state
        }
    }

    suspend fun uploadSalary(userId: String, salary: SalaryEntity) = withContext(Dispatchers.IO) {
        val fs = firestore ?: return@withContext
        val data = mapOf(
            "id" to salary.id,
            "monthlySalary" to salary.monthlySalary,
            "currencySymbol" to salary.currencySymbol,
            "paydayOfMonth" to salary.paydayOfMonth,
            "monthYearKey" to salary.monthYearKey
        )
        try {
            fs.collection("users")
                .document(userId)
                .collection("settings")
                .document("salary")
                .set(data)
                .await()
        } catch (_: Exception) {
            // Silently handle offline/error state
        }
    }

    suspend fun uploadAppSettings(userId: String, settings: AppSettingsEntity) = withContext(Dispatchers.IO) {
        val fs = firestore ?: return@withContext
        val data = mapOf(
            "id" to settings.id,
            "language" to settings.language,
            "currencyCode" to settings.currencyCode,
            "isOnboardingCompleted" to settings.isOnboardingCompleted,
            "hasCompletedPreferencesSetup" to settings.hasCompletedPreferencesSetup,
            "userName" to settings.userName,
            "userEmail" to settings.userEmail,
            "isProUser" to settings.isProUser,
            "appliedPromoCode" to settings.appliedPromoCode,
            "isDarkMode" to settings.isDarkMode,
            "themeMode" to settings.themeMode,
            "accentColorHex" to settings.accentColorHex,
            "lastSyncTimestamp" to System.currentTimeMillis()
        )
        try {
            fs.collection("users")
                .document(userId)
                .collection("settings")
                .document("app_settings")
                .set(data)
                .await()
        } catch (_: Exception) {
            // Silently handle offline/error state
        }
    }

    suspend fun uploadCategory(userId: String, category: CategoryEntity) = withContext(Dispatchers.IO) {
        val fs = firestore ?: return@withContext
        val docId = if (category.id != 0) category.id.toString() else System.currentTimeMillis().toString()
        val data = mapOf(
            "id" to category.id,
            "nameAr" to category.nameAr,
            "nameEn" to category.nameEn,
            "nameFr" to category.nameFr,
            "iconName" to category.iconName,
            "colorHex" to category.colorHex,
            "budgetLimit" to category.budgetLimit,
            "isCustom" to category.isCustom
        )
        try {
            fs.collection("users")
                .document(userId)
                .collection("categories")
                .document(docId)
                .set(data)
                .await()
        } catch (_: Exception) {
            // Silently handle offline/error state
        }
    }

    suspend fun uploadSavingsGoal(userId: String, goal: SavingsGoalEntity) = withContext(Dispatchers.IO) {
        val fs = firestore ?: return@withContext
        val docId = if (goal.id != 0) goal.id.toString() else System.currentTimeMillis().toString()
        val data = mapOf(
            "id" to goal.id,
            "title" to goal.title,
            "targetAmount" to goal.targetAmount,
            "currentAmount" to goal.currentAmount,
            "targetDateEpochMs" to goal.targetDateEpochMs,
            "iconName" to goal.iconName,
            "colorHex" to goal.colorHex
        )
        try {
            fs.collection("users")
                .document(userId)
                .collection("goals")
                .document(docId)
                .set(data)
                .await()
        } catch (_: Exception) {
            // Silently handle offline/error state
        }
    }

    suspend fun uploadDebt(userId: String, debt: DebtEntity) = withContext(Dispatchers.IO) {
        val fs = firestore ?: return@withContext
        val docId = if (debt.id != 0) debt.id.toString() else System.currentTimeMillis().toString()
        val data = mapOf(
            "id" to debt.id,
            "title" to debt.title,
            "totalAmount" to debt.totalAmount,
            "remainingAmount" to debt.remainingAmount,
            "monthlyInstallment" to debt.monthlyInstallment,
            "dueDay" to debt.dueDay,
            "notes" to debt.notes
        )
        try {
            fs.collection("users")
                .document(userId)
                .collection("debts")
                .document(docId)
                .set(data)
                .await()
        } catch (_: Exception) {
            // Silently handle offline/error state
        }
    }

    suspend fun uploadRecurringExpense(userId: String, recurring: RecurringExpenseEntity) = withContext(Dispatchers.IO) {
        val fs = firestore ?: return@withContext
        val docId = if (recurring.id != 0) recurring.id.toString() else System.currentTimeMillis().toString()
        val data = mapOf(
            "id" to recurring.id,
            "title" to recurring.title,
            "amount" to recurring.amount,
            "categoryId" to recurring.categoryId,
            "dayOfMonth" to recurring.dayOfMonth,
            "isAutoDeduct" to recurring.isAutoDeduct,
            "isEnabled" to recurring.isEnabled,
            "notes" to recurring.notes
        )
        try {
            fs.collection("users")
                .document(userId)
                .collection("recurring")
                .document(docId)
                .set(data)
                .await()
        } catch (_: Exception) {
            // Silently handle offline/error state
        }
    }

    suspend fun syncAllLocalToCloud(
        userId: String,
        salary: SalaryEntity?,
        categories: List<CategoryEntity>,
        transactions: List<TransactionEntity>,
        goals: List<SavingsGoalEntity>,
        debts: List<DebtEntity> = emptyList(),
        recurring: List<RecurringExpenseEntity> = emptyList(),
        appSettings: AppSettingsEntity? = null
    ) = withContext(Dispatchers.IO) {
        if (appSettings != null) uploadAppSettings(userId, appSettings)
        if (salary != null) uploadSalary(userId, salary)
        categories.forEach { uploadCategory(userId, it) }
        transactions.forEach { uploadTransaction(userId, it) }
        goals.forEach { uploadSavingsGoal(userId, it) }
        debts.forEach { uploadDebt(userId, it) }
        recurring.forEach { uploadRecurringExpense(userId, it) }
    }

    suspend fun downloadCloudToLocal(
        userId: String,
        repository: com.example.data.repository.WaferRepository
    ): Boolean = withContext(Dispatchers.IO) {
        val fs = firestore ?: return@withContext false
        var itemCount = 0
        try {
            val userRef = fs.collection("users").document(userId)

            // 0. Download App Settings (from users/{userId}/settings/app_settings)
            val appSettingsDoc = userRef.collection("settings").document("app_settings").get().await()
            if (appSettingsDoc.exists()) {
                val currentLocalSettings = repository.getAppSettingsOneShot() ?: AppSettingsEntity()
                val lang = appSettingsDoc.getString("language") ?: currentLocalSettings.language
                val currCode = appSettingsDoc.getString("currencyCode") ?: currentLocalSettings.currencyCode
                val isPro = appSettingsDoc.getBoolean("isProUser") ?: currentLocalSettings.isProUser
                val promo = appSettingsDoc.getString("appliedPromoCode") ?: currentLocalSettings.appliedPromoCode
                val uName = appSettingsDoc.getString("userName") ?: currentLocalSettings.userName
                val uEmail = appSettingsDoc.getString("userEmail") ?: currentLocalSettings.userEmail
                val isDark = appSettingsDoc.getBoolean("isDarkMode") ?: currentLocalSettings.isDarkMode
                val theme = appSettingsDoc.getString("themeMode") ?: currentLocalSettings.themeMode
                val accent = appSettingsDoc.getString("accentColorHex") ?: currentLocalSettings.accentColorHex

                val restoredSettings = currentLocalSettings.copy(
                    language = lang,
                    currencyCode = currCode,
                    isProUser = isPro,
                    appliedPromoCode = promo,
                    hasCompletedPreferencesSetup = true,
                    isOnboardingCompleted = true,
                    userName = uName,
                    userEmail = uEmail,
                    isDarkMode = isDark,
                    themeMode = theme,
                    accentColorHex = accent
                )
                repository.updateSettings(restoredSettings)
                itemCount++
            }

            // 1. Download Salary Settings
            val salaryDoc = userRef.collection("settings").document("salary").get().await()
            if (salaryDoc.exists()) {
                val id = salaryDoc.getIntVal("id", 1)
                val monthlySalary = salaryDoc.getDoubleVal("monthlySalary")
                val currencySymbol = salaryDoc.getString("currencySymbol") ?: "ر.س"
                val paydayOfMonth = salaryDoc.getIntVal("paydayOfMonth", 27)
                val monthYearKey = salaryDoc.getString("monthYearKey") ?: ""

                val salary = SalaryEntity(
                    id = id,
                    monthlySalary = if (monthlySalary > 0) monthlySalary else 10000.0,
                    currencySymbol = currencySymbol,
                    paydayOfMonth = paydayOfMonth,
                    monthYearKey = monthYearKey
                )
                repository.saveSalary(salary)

                // Skip preferences setup if salary settings exist in cloud
                val currentLocalSettings = repository.getAppSettingsOneShot() ?: AppSettingsEntity()
                repository.updateSettings(
                    currentLocalSettings.copy(
                        hasCompletedPreferencesSetup = true,
                        isOnboardingCompleted = true
                    )
                )
                itemCount++
            }

            // 2. Download Categories
            val categoriesDocs = userRef.collection("categories").get().await()
            for (doc in categoriesDocs.documents) {
                val id = doc.getIntVal("id", doc.id.toIntOrNull() ?: 0)
                val nameAr = doc.getString("nameAr") ?: doc.getString("name") ?: ""
                if (nameAr.isBlank() && doc.getString("nameEn").isNullOrBlank()) continue
                val nameEn = doc.getString("nameEn") ?: ""
                val nameFr = doc.getString("nameFr") ?: ""
                val iconName = doc.getString("iconName") ?: "category"
                val colorHex = doc.getString("colorHex") ?: "#4F46E5"
                val budgetLimit = doc.getDoubleVal("budgetLimit")
                val isCustom = doc.getBoolean("isCustom") ?: false

                val cat = CategoryEntity(
                    id = id,
                    nameAr = nameAr,
                    nameEn = nameEn,
                    nameFr = nameFr,
                    iconName = iconName,
                    colorHex = colorHex,
                    budgetLimit = budgetLimit,
                    isCustom = isCustom
                )
                repository.addCategory(cat)
                itemCount++
            }

            // 3. Download Transactions
            val txDocs = userRef.collection("transactions").get().await()
            for (doc in txDocs.documents) {
                val id = doc.getLongVal("id", doc.id.toLongOrNull() ?: 0L)
                val title = doc.getString("title") ?: doc.getString("name") ?: ""
                if (title.isBlank()) continue
                val amount = doc.getDoubleVal("amount")
                val categoryId = doc.getIntVal("categoryId", 1)
                val dateEpochMs = doc.getLongVal("dateEpochMs", System.currentTimeMillis())

                val typeStr = doc.getString("type") ?: "EXPENSE"
                val type = try { TransactionType.valueOf(typeStr) } catch (_: Exception) { TransactionType.EXPENSE }

                val methodStr = doc.getString("paymentMethod") ?: "CASH"
                val paymentMethod = try { PaymentMethod.valueOf(methodStr) } catch (_: Exception) { PaymentMethod.CASH }

                val notes = doc.getString("notes") ?: ""
                val isRecurring = doc.getBoolean("isRecurring") ?: false
                val isGooglePayImported = doc.getBoolean("isGooglePayImported") ?: false
                val isSmsAutoImported = doc.getBoolean("isSmsAutoImported") ?: false
                val isConfirmed = doc.getBoolean("isConfirmed") ?: true

                val tx = TransactionEntity(
                    id = id,
                    title = title,
                    amount = amount,
                    categoryId = categoryId,
                    dateEpochMs = dateEpochMs,
                    type = type,
                    paymentMethod = paymentMethod,
                    notes = notes,
                    isRecurring = isRecurring,
                    isGooglePayImported = isGooglePayImported,
                    isSmsAutoImported = isSmsAutoImported,
                    isConfirmed = isConfirmed
                )
                repository.addTransaction(tx)
                itemCount++
            }

            // 4. Download Savings Goals
            val goalDocs = userRef.collection("goals").get().await()
            for (doc in goalDocs.documents) {
                val id = doc.getIntVal("id", doc.id.toIntOrNull() ?: 0)
                val title = doc.getString("title") ?: ""
                if (title.isBlank()) continue
                val targetAmount = doc.getDoubleVal("targetAmount")
                val currentAmount = doc.getDoubleVal("currentAmount")
                val targetDateEpochMs = doc.getLongVal("targetDateEpochMs", System.currentTimeMillis())
                val iconName = doc.getString("iconName") ?: "savings"
                val colorHex = doc.getString("colorHex") ?: "#0F766E"

                val goal = SavingsGoalEntity(
                    id = id,
                    title = title,
                    targetAmount = targetAmount,
                    currentAmount = currentAmount,
                    targetDateEpochMs = targetDateEpochMs,
                    iconName = iconName,
                    colorHex = colorHex
                )
                repository.addSavingsGoal(goal)
                itemCount++
            }

            // 5. Download Debts
            val debtDocs = userRef.collection("debts").get().await()
            for (doc in debtDocs.documents) {
                val id = doc.getIntVal("id", doc.id.toIntOrNull() ?: 0)
                val title = doc.getString("title") ?: ""
                if (title.isBlank()) continue
                val totalAmount = doc.getDoubleVal("totalAmount")
                val remainingAmount = doc.getDoubleVal("remainingAmount")
                val monthlyInstallment = doc.getDoubleVal("monthlyInstallment")
                val dueDay = doc.getIntVal("dueDay", 1)
                val notes = doc.getString("notes") ?: ""

                val debt = DebtEntity(
                    id = id,
                    title = title,
                    totalAmount = totalAmount,
                    remainingAmount = remainingAmount,
                    monthlyInstallment = monthlyInstallment,
                    dueDay = dueDay,
                    notes = notes
                )
                repository.addDebt(debt)
                itemCount++
            }

            // 6. Download Recurring Expenses
            val recurringDocs = userRef.collection("recurring").get().await()
            for (doc in recurringDocs.documents) {
                val id = doc.getIntVal("id", doc.id.toIntOrNull() ?: 0)
                val title = doc.getString("title") ?: ""
                if (title.isBlank()) continue
                val amount = doc.getDoubleVal("amount")
                val categoryId = doc.getIntVal("categoryId", 1)
                val dayOfMonth = doc.getIntVal("dayOfMonth", 1)
                val isAutoDeduct = doc.getBoolean("isAutoDeduct") ?: true
                val isEnabled = doc.getBoolean("isEnabled") ?: true
                val notes = doc.getString("notes") ?: ""

                val rec = RecurringExpenseEntity(
                    id = id,
                    title = title,
                    amount = amount,
                    categoryId = categoryId,
                    dayOfMonth = dayOfMonth,
                    isAutoDeduct = isAutoDeduct,
                    isEnabled = isEnabled,
                    notes = notes
                )
                repository.addRecurringExpense(rec)
                itemCount++
            }

            return@withContext (itemCount > 0)
        } catch (_: Exception) {
            return@withContext false
        }
    }
}
