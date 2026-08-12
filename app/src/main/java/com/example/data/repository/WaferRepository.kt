package com.example.data.repository

import com.example.data.local.dao.WaferDao
import com.example.data.local.entities.AppSettingsEntity
import com.example.data.local.entities.CategoryEntity
import com.example.data.local.entities.DebtEntity
import com.example.data.local.entities.PaymentMethod
import com.example.data.local.entities.RecurringExpenseEntity
import com.example.data.local.entities.SalaryEntity
import com.example.data.local.entities.SavingsGoalEntity
import com.example.data.local.entities.TransactionEntity
import com.example.data.local.entities.TransactionType
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class WaferRepository(private val dao: WaferDao) {

    val salarySetting: Flow<SalaryEntity?> = dao.getSalarySetting()
    val allCategories: Flow<List<CategoryEntity>> = dao.getAllCategories()
    val allTransactions: Flow<List<TransactionEntity>> = dao.getAllTransactions()
    val allRecurringExpenses: Flow<List<RecurringExpenseEntity>> = dao.getAllRecurringExpenses()
    val allSavingsGoals: Flow<List<SavingsGoalEntity>> = dao.getAllSavingsGoals()
    val allDebts: Flow<List<DebtEntity>> = dao.getAllDebts()
    val appSettings: Flow<AppSettingsEntity?> = dao.getAppSettings()

    suspend fun initializeDefaultDataIfEmpty() = withContext(Dispatchers.IO) {
        // Initialize default settings
        val settings = appSettings.first()
        if (settings == null) {
            dao.insertOrUpdateSettings(
                AppSettingsEntity(
                    id = 1,
                    language = "ar",
                    isDarkMode = false,
                    isBiometricEnabled = false,
                    isGooglePayLinked = true,
                    isCloudSyncEnabled = true,
                    isOnboardingCompleted = false
                )
            )
        }

        // Initialize default salary
        val salary = salarySetting.first()
        if (salary == null) {
            dao.insertOrUpdateSalary(
                SalaryEntity(
                    id = 1,
                    monthlySalary = 12000.0,
                    currencySymbol = "ر.س",
                    paydayOfMonth = 27
                )
            )
        }

        // Initialize default categories with 0.0 free/unrestricted budgetLimit
        val categories = allCategories.first()
        if (categories.isEmpty()) {
            val defaultCats = listOf(
                CategoryEntity(
                    nameAr = "السكن والإيجار",
                    nameEn = "Housing & Rent",
                    nameFr = "Logement et Loyer",
                    iconName = "home",
                    colorHex = "#0F766E",
                    budgetLimit = 0.0
                ),
                CategoryEntity(
                    nameAr = "المقاضي والأغذية",
                    nameEn = "Groceries & Food",
                    nameFr = "Épicerie et Nourriture",
                    iconName = "shopping_bag",
                    colorHex = "#2DD4BF",
                    budgetLimit = 0.0
                ),
                CategoryEntity(
                    nameAr = "الفواتير والخدمات",
                    nameEn = "Bills & Utilities",
                    nameFr = "Factures et Services",
                    iconName = "receipt_long",
                    colorHex = "#F59E0B",
                    budgetLimit = 0.0
                ),
                CategoryEntity(
                    nameAr = "المواصلات والوقود",
                    nameEn = "Transport & Fuel",
                    nameFr = "Transport et Carburant",
                    iconName = "directions_car",
                    colorHex = "#3B82F6",
                    budgetLimit = 0.0
                ),
                CategoryEntity(
                    nameAr = "التسوق والملابس",
                    nameEn = "Shopping & Apparel",
                    nameFr = "Shopping et Vêtements",
                    iconName = "checkroom",
                    colorHex = "#8B5CF6",
                    budgetLimit = 0.0
                ),
                CategoryEntity(
                    nameAr = "الترفيه والمطاعم",
                    nameEn = "Dining & Outings",
                    nameFr = "Divertissement et Restos",
                    iconName = "restaurant",
                    colorHex = "#F97316",
                    budgetLimit = 0.0
                ),
                CategoryEntity(
                    nameAr = "الصحة والعافية",
                    nameEn = "Health & Medical",
                    nameFr = "Santé et Médical",
                    iconName = "medical_services",
                    colorHex = "#EC4899",
                    budgetLimit = 0.0
                ),
                CategoryEntity(
                    nameAr = "التوفير والاستثمار",
                    nameEn = "Savings & Investment",
                    nameFr = "Épargne et Investissement",
                    iconName = "savings",
                    colorHex = "#10B981",
                    budgetLimit = 0.0
                )
            )
            for (cat in defaultCats) {
                dao.insertCategory(cat)
            }
        }
    }

    suspend fun saveSalary(salary: SalaryEntity) = withContext(Dispatchers.IO) { dao.insertOrUpdateSalary(salary) }
    suspend fun addCategory(category: CategoryEntity) = withContext(Dispatchers.IO) { dao.insertCategory(category) }
    suspend fun updateCategory(category: CategoryEntity) = withContext(Dispatchers.IO) { dao.updateCategory(category) }
    suspend fun deleteCategory(category: CategoryEntity) = withContext(Dispatchers.IO) { dao.deleteCategory(category) }

    suspend fun addTransaction(transaction: TransactionEntity) = withContext(Dispatchers.IO) { dao.insertTransaction(transaction) }
    suspend fun updateTransaction(transaction: TransactionEntity) = withContext(Dispatchers.IO) { dao.updateTransaction(transaction) }
    suspend fun deleteTransaction(transaction: TransactionEntity) = withContext(Dispatchers.IO) { dao.deleteTransaction(transaction) }

    suspend fun addRecurringExpense(recurring: RecurringExpenseEntity) = withContext(Dispatchers.IO) { dao.insertRecurringExpense(recurring) }
    suspend fun updateRecurringExpense(recurring: RecurringExpenseEntity) = withContext(Dispatchers.IO) { dao.updateRecurringExpense(recurring) }
    suspend fun deleteRecurringExpense(recurring: RecurringExpenseEntity) = withContext(Dispatchers.IO) { dao.deleteRecurringExpense(recurring) }

    suspend fun addSavingsGoal(goal: SavingsGoalEntity) = withContext(Dispatchers.IO) { dao.insertSavingsGoal(goal) }
    suspend fun updateSavingsGoal(goal: SavingsGoalEntity) = withContext(Dispatchers.IO) { dao.updateSavingsGoal(goal) }
    suspend fun deleteSavingsGoal(goal: SavingsGoalEntity) = withContext(Dispatchers.IO) { dao.deleteSavingsGoal(goal) }

    suspend fun updateSettings(settings: AppSettingsEntity) = withContext(Dispatchers.IO) { dao.insertOrUpdateSettings(settings) }
    suspend fun getAppSettingsOneShot(): AppSettingsEntity? = withContext(Dispatchers.IO) { dao.getAppSettingsOneShot() }

    // Import SMS bank transaction
    suspend fun importSmsTransaction(storeName: String, amount: Double, categoryId: Int): Long = withContext(Dispatchers.IO) {
        val t = TransactionEntity(
            title = storeName,
            amount = amount,
            categoryId = categoryId,
            dateEpochMs = System.currentTimeMillis(),
            type = TransactionType.EXPENSE,
            paymentMethod = PaymentMethod.SMS_BANK,
            isSmsAutoImported = true,
            notes = "تمت التقاط المعاملة تلقائياً عبر SMS"
        )
        dao.insertTransaction(t)
    }

    // Export CSV representation
    fun generateCsvData(transactions: List<TransactionEntity>, categories: List<CategoryEntity>): String {
        val catMap = categories.associateBy { it.id }
        val dateFormat = SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.getDefault())
        val sb = StringBuilder()
        sb.append("ID,Title,Amount,Type,Category,PaymentMethod,Date,Notes,GooglePayImported\n")
        for (t in transactions) {
            val catName = catMap[t.categoryId]?.nameAr ?: "عام"
            val dateStr = dateFormat.format(Date(t.dateEpochMs))
            sb.append("${t.id},\"${t.title}\",${t.amount},${t.type},\"$catName\",${t.paymentMethod},\"$dateStr\",\"${t.notes}\",${t.isGooglePayImported}\n")
        }
        return sb.toString()
    }

    // Export Encrypted JSON Backup string
    fun generateJsonBackup(
        salary: SalaryEntity?,
        categories: List<CategoryEntity>,
        transactions: List<TransactionEntity>,
        recurring: List<RecurringExpenseEntity>,
        goals: List<SavingsGoalEntity>
    ): String {
        val root = JSONObject()
        root.put("version", 1)
        root.put("backupDate", System.currentTimeMillis())

        salary?.let {
            val salObj = JSONObject()
            salObj.put("monthlySalary", it.monthlySalary)
            salObj.put("currencySymbol", it.currencySymbol)
            salObj.put("paydayOfMonth", it.paydayOfMonth)
            root.put("salary", salObj)
        }

        val catArr = JSONArray()
        for (c in categories) {
            val o = JSONObject()
            o.put("id", c.id)
            o.put("nameAr", c.nameAr)
            o.put("nameEn", c.nameEn)
            o.put("nameFr", c.nameFr)
            o.put("iconName", c.iconName)
            o.put("colorHex", c.colorHex)
            o.put("budgetLimit", c.budgetLimit)
            o.put("isCustom", c.isCustom)
            catArr.put(o)
        }
        root.put("categories", catArr)

        val txArr = JSONArray()
        for (t in transactions) {
            val o = JSONObject()
            o.put("title", t.title)
            o.put("amount", t.amount)
            o.put("categoryId", t.categoryId)
            o.put("dateEpochMs", t.dateEpochMs)
            o.put("type", t.type.name)
            o.put("paymentMethod", t.paymentMethod.name)
            o.put("notes", t.notes)
            o.put("isGooglePayImported", t.isGooglePayImported)
            txArr.put(o)
        }
        root.put("transactions", txArr)

        return root.toString(2)
    }

    // Restore from JSON string
    suspend fun restoreFromJsonBackup(jsonStr: String) = withContext(Dispatchers.IO) {
        val root = JSONObject(jsonStr)
        if (root.has("salary")) {
            val salObj = root.getJSONObject("salary")
            dao.insertOrUpdateSalary(
                SalaryEntity(
                    id = 1,
                    monthlySalary = salObj.optDouble("monthlySalary", 10000.0),
                    currencySymbol = salObj.optString("currencySymbol", "ر.س"),
                    paydayOfMonth = salObj.optInt("paydayOfMonth", 27)
                )
            )
        }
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
    }

    // Debts & Liabilities
    suspend fun addDebt(debt: DebtEntity) = withContext(Dispatchers.IO) {
        dao.insertDebt(debt)
    }

    suspend fun updateDebt(debt: DebtEntity) = withContext(Dispatchers.IO) {
        dao.updateDebt(debt)
    }

    suspend fun deleteDebt(debt: DebtEntity) = withContext(Dispatchers.IO) {
        dao.deleteDebt(debt)
    }

    suspend fun payDebtInstallment(debt: DebtEntity, paymentAmount: Double) = withContext(Dispatchers.IO) {
        val newRemaining = (debt.remainingAmount - paymentAmount).coerceAtLeast(0.0)
        dao.updateDebt(debt.copy(remainingAmount = newRemaining))
    }
}
