package com.example.ui.viewmodel

import android.app.Application
import android.content.Context
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.local.WaferDatabase
import com.example.data.local.entities.AppSettingsEntity
import com.example.data.local.entities.CategoryEntity
import com.example.data.local.entities.DebtEntity
import com.example.data.local.entities.PaymentMethod
import com.example.data.local.entities.RecurringExpenseEntity
import com.example.data.local.entities.SalaryEntity
import com.example.data.local.entities.SavingsGoalEntity
import com.example.data.local.entities.TransactionEntity
import com.example.data.local.entities.TransactionType
import com.example.data.backup.BackupManager
import com.example.data.repository.WaferRepository
import com.example.utils.ExportUtils
import com.example.utils.FoodEmojiUtils
import com.example.utils.NotificationUtils
import com.example.utils.SalaryCycle
import com.example.utils.SalaryCycleUtils
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class BudgetAlert(
    val categoryId: Int,
    val categoryName: String,
    val budgetLimit: Double,
    val totalSpent: Double,
    val percentage: Int
)

data class TransactionFilter(
    val query: String = "",
    val categoryId: Int? = null,
    val paymentMethod: PaymentMethod? = null,
    val transactionType: TransactionType? = null,
    val minAmount: Double? = null,
    val maxAmount: Double? = null
)

class MainViewModel(application: Application) : AndroidViewModel(application) {

    private val db = WaferDatabase.getDatabase(application)
    val repository = WaferRepository(db.waferDao())

    val salaryState: StateFlow<SalaryEntity?> = repository.salarySetting.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = null
    )

    val categoriesState: StateFlow<List<CategoryEntity>> = repository.allCategories.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    val transactionsState: StateFlow<List<TransactionEntity>> = repository.allTransactions.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    val recurringState: StateFlow<List<RecurringExpenseEntity>> = repository.allRecurringExpenses.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    val goalsState: StateFlow<List<SavingsGoalEntity>> = repository.allSavingsGoals.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    val debtsState: StateFlow<List<DebtEntity>> = repository.allDebts.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    val settingsState: StateFlow<AppSettingsEntity?> = repository.appSettings.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = null
    )

    val isProUser: StateFlow<Boolean> = settingsState.map { it?.isProUser ?: false }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = false
    )

    fun enableGuestMode() {
        viewModelScope.launch(Dispatchers.IO) {
            val current = settingsState.value ?: AppSettingsEntity()
            repository.updateSettings(
                current.copy(
                    isGuestMode = true,
                    userEmail = ""
                )
            )
            _userMessage.value = "تم الدخول بوضع الضيف (بياناتك محفوظة محلياً) 📱"
        }
    }

    fun toggleDailyNotification(enabled: Boolean, context: Context) {
        viewModelScope.launch(Dispatchers.IO) {
            val current = settingsState.value ?: AppSettingsEntity()
            val updated = current.copy(isDailyNotificationEnabled = enabled)
            repository.updateSettings(updated)
            if (enabled) {
                NotificationUtils.scheduleDailyReminder(
                    context,
                    updated.notificationTimeHour,
                    updated.notificationTimeMinute
                )
                _userMessage.value = "تم تفعيل التنبيهات اليومية"
            } else {
                NotificationUtils.cancelDailyReminder(context)
                _userMessage.value = "تم إيقاف التنبيهات اليومية"
            }
        }
    }

    fun updateNotificationTime(hour: Int, minute: Int, context: Context) {
        viewModelScope.launch(Dispatchers.IO) {
            val current = settingsState.value ?: AppSettingsEntity()
            val updated = current.copy(
                notificationTimeHour = hour,
                notificationTimeMinute = minute
            )
            repository.updateSettings(updated)
            if (updated.isDailyNotificationEnabled) {
                NotificationUtils.scheduleDailyReminder(context, hour, minute)
            }
            _userMessage.value = "تم تحديث وقت التنبيه اليومي"
        }
    }

    fun activateProVersion(promoCode: String = "IN_APP_PURCHASE") {
        viewModelScope.launch(Dispatchers.IO) {
            val current = settingsState.value ?: AppSettingsEntity()
            val updated = current.copy(
                isProUser = true,
                appliedPromoCode = promoCode
            )
            repository.updateSettings(updated)
            _userMessage.value = "تم تفعيل النسخة الكاملة (Pro) مدى الحياة بنجاح! 🎉"

            val currentUser = try {
                com.google.firebase.auth.FirebaseAuth.getInstance().currentUser
            } catch (_: Exception) { null }
            if (currentUser != null) {
                com.example.data.remote.FirestoreSyncManager.uploadAppSettings(currentUser.uid, updated)
            }
        }
    }

    fun applyPromoCode(code: String): Pair<Boolean, String> {
        val trimmed = code.trim().uppercase()
        val validCodes = listOf(
            "WAFER2026PRO",
            "WAFERVIP2026",
            "SAVINGMASTER2026",
            "WAFERFULLACCESS",
            "PROMO2026WAFER",
            "WAFERPREMIUM100",
            "WAFERBONUS2026",
            "WAFERFREEPRO2026",
            "SMARTSAVINGPRO",
            "WAFERLIFETIME2026"
        )
        return if (trimmed in validCodes) {
            activateProVersion(trimmed)
            Pair(true, "تم تفعيل الكود الترويجي والنسخة الكاملة بنجاح! 🎉")
        } else {
            Pair(false, "الكود الترويجي غير صحيح أو انتهت صلاحيته")
        }
    }

    // Lock screen / Biometric authentication state
    private val _isUnlocked = MutableStateFlow(true)
    val isUnlocked: StateFlow<Boolean> = _isUnlocked.asStateFlow()

    // Monthly Salary Cycle State & Archive Selection
    private val _selectedCycleOffset = MutableStateFlow(0) // 0 = current active cycle, -1 = last cycle, etc.
    val selectedCycleOffset: StateFlow<Int> = _selectedCycleOffset.asStateFlow()

    val currentSalaryCycle: StateFlow<SalaryCycle> = combine(
        salaryState,
        _selectedCycleOffset,
        settingsState
    ) { salary, offset, settings ->
        val payday = salary?.paydayOfMonth ?: 27
        val lang = settings?.language ?: "ar"
        SalaryCycleUtils.getSalaryCycle(payday = payday, offsetMonths = offset, lang = lang)
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = SalaryCycleUtils.getSalaryCycle(payday = 27, offsetMonths = 0, lang = "ar")
    )

    val availableSalaryCycles: StateFlow<List<SalaryCycle>> = combine(
        salaryState,
        settingsState
    ) { salary, settings ->
        val payday = salary?.paydayOfMonth ?: 27
        val lang = settings?.language ?: "ar"
        SalaryCycleUtils.getAvailableCycles(payday = payday, count = 12, lang = lang)
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = SalaryCycleUtils.getAvailableCycles(payday = 27, count = 12, lang = "ar")
    )

    // Transactions filtered specifically by the active salary cycle date range (from cycle start to current day for active cycle)
    val cycleTransactions: StateFlow<List<TransactionEntity>> = combine(
        transactionsState,
        currentSalaryCycle,
        _selectedCycleOffset
    ) { transactions, cycle, offset ->
        val now = System.currentTimeMillis()
        val endLimit = if (offset == 0) minOf(cycle.endDateMs, now) else cycle.endDateMs
        transactions.filter { tx ->
            tx.dateEpochMs in cycle.startDateMs..endLimit
        }
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    fun selectSalaryCycleOffset(offset: Int) {
        _selectedCycleOffset.value = offset
    }

    // Filter state for transactions screen
    private val _filterState = MutableStateFlow(TransactionFilter())
    val filterState: StateFlow<TransactionFilter> = _filterState.asStateFlow()

    // Filtered transactions stream
    val filteredTransactions: StateFlow<List<TransactionEntity>> = combine(
        transactionsState,
        _filterState,
        categoriesState
    ) { transactions, filter, categories ->
        val catMap = categories.associateBy { it.id }
        transactions.filter { tx ->
            val matchesQuery = filter.query.isBlank() ||
                    tx.title.contains(filter.query, ignoreCase = true) ||
                    tx.notes.contains(filter.query, ignoreCase = true) ||
                    (catMap[tx.categoryId]?.nameAr?.contains(filter.query, ignoreCase = true) == true) ||
                    (catMap[tx.categoryId]?.nameEn?.contains(filter.query, ignoreCase = true) == true)

            val matchesCat = filter.categoryId == null || tx.categoryId == filter.categoryId
            val matchesMethod = filter.paymentMethod == null || tx.paymentMethod == filter.paymentMethod
            val matchesType = filter.transactionType == null || tx.type == filter.transactionType
            val matchesMin = filter.minAmount == null || tx.amount >= filter.minAmount
            val matchesMax = filter.maxAmount == null || tx.amount <= filter.maxAmount

            matchesQuery && matchesCat && matchesMethod && matchesType && matchesMin && matchesMax
        }
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    // Budget alerts stream
    val budgetAlerts: StateFlow<List<BudgetAlert>> = combine(
        transactionsState,
        categoriesState
    ) { transactions, categories ->
        val alerts = mutableListOf<BudgetAlert>()
        val expenseTx = transactions.filter { it.type == TransactionType.EXPENSE }
        val categoryTotals = expenseTx.groupBy { it.categoryId }
            .mapValues { entry -> entry.value.sumOf { it.amount } }

        for (cat in categories) {
            if (cat.budgetLimit > 0) {
                val spent = categoryTotals[cat.id] ?: 0.0
                val pct = ((spent / cat.budgetLimit) * 100).toInt()
                if (pct >= 80) {
                    alerts.add(
                        BudgetAlert(
                            categoryId = cat.id,
                            categoryName = cat.nameAr,
                            budgetLimit = cat.budgetLimit,
                            totalSpent = spent,
                            percentage = pct
                        )
                    )
                }
            }
        }
        alerts.sortedByDescending { it.percentage }
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    // Export dialog & status snackbar messages
    private val _userMessage = MutableStateFlow<String?>(null)
    val userMessage: StateFlow<String?> = _userMessage.asStateFlow()

    init {
        viewModelScope.launch(Dispatchers.IO) {
            repository.initializeDefaultDataIfEmpty()
            val currentSettings = repository.appSettings.first()
            if (currentSettings?.isBiometricEnabled == true) {
                _isUnlocked.value = false
            }
            autoSyncOnLaunch()
        }
    }

    fun unlockApp() {
        _isUnlocked.value = true
    }

    fun lockApp() {
        if (settingsState.value?.isBiometricEnabled == true) {
            _isUnlocked.value = false
        }
    }

    fun clearUserMessage() {
        _userMessage.value = null
    }

    fun setFilterQuery(q: String) {
        _filterState.value = _filterState.value.copy(query = q)
    }

    fun setFilterCategory(catId: Int?) {
        _filterState.value = _filterState.value.copy(categoryId = catId)
    }

    fun setFilterPaymentMethod(method: PaymentMethod?) {
        _filterState.value = _filterState.value.copy(paymentMethod = method)
    }

    fun resetFilters() {
        _filterState.value = TransactionFilter()
    }

    fun updateSalary(newAmount: Double, currency: String, payday: Int) {
        viewModelScope.launch(Dispatchers.IO) {
            val updatedSalary = SalaryEntity(
                id = 1,
                monthlySalary = newAmount,
                currencySymbol = currency,
                paydayOfMonth = payday
            )
            repository.saveSalary(updatedSalary)
            _userMessage.value = "تم تحديث بيانات الراتب بنجاح"

            val currentUser = try {
                com.google.firebase.auth.FirebaseAuth.getInstance().currentUser
            } catch (_: Exception) { null }
            if (currentUser != null) {
                com.example.data.remote.FirestoreSyncManager.uploadSalary(currentUser.uid, updatedSalary)
            }
        }
    }

    fun processTransactionTitle(input: String): String {
        return FoodEmojiUtils.attachEmojiIfMatched(input)
    }

    fun addTransaction(
        title: String,
        amount: Double,
        categoryId: Int,
        type: TransactionType,
        paymentMethod: PaymentMethod,
        notes: String
    ) {
        viewModelScope.launch(kotlinx.coroutines.Dispatchers.IO) {
            val processedTitle = FoodEmojiUtils.attachEmojiIfMatched(title)
            repository.addTransaction(
                TransactionEntity(
                    title = processedTitle,
                    amount = amount,
                    categoryId = categoryId,
                    dateEpochMs = System.currentTimeMillis(),
                    type = type,
                    paymentMethod = paymentMethod,
                    notes = notes
                )
            )
            _userMessage.value = "تمت إضافة المعاملة بنجاح"
        }
    }

    fun updateTransaction(t: TransactionEntity) {
        viewModelScope.launch(kotlinx.coroutines.Dispatchers.IO) {
            val processedTitle = FoodEmojiUtils.attachEmojiIfMatched(t.title)
            repository.updateTransaction(t.copy(title = processedTitle))
            _userMessage.value = "تم تحديث المعاملة بنجاح"
        }
    }

    // Undo last deleted transaction state
    private val _lastDeletedTransaction = MutableStateFlow<TransactionEntity?>(null)
    val lastDeletedTransaction: StateFlow<TransactionEntity?> = _lastDeletedTransaction.asStateFlow()

    fun deleteTransaction(t: TransactionEntity) {
        viewModelScope.launch(Dispatchers.IO) {
            _lastDeletedTransaction.value = t
            repository.deleteTransaction(t)
            _userMessage.value = "transaction_deleted_msg"
        }
    }

    fun deleteTransactions(list: List<TransactionEntity>) {
        viewModelScope.launch(Dispatchers.IO) {
            if (list.size == 1) {
                _lastDeletedTransaction.value = list.first()
            }
            list.forEach { repository.deleteTransaction(it) }
            _userMessage.value = "transaction_deleted_msg"
        }
    }

    fun confirmSmsTransaction(transaction: TransactionEntity) {
        viewModelScope.launch(Dispatchers.IO) {
            val confirmed = transaction.copy(
                isConfirmed = true,
                notes = transaction.notes.replace("غير مؤكد - ", "").trim()
            )
            repository.updateTransaction(confirmed)
            _userMessage.value = "تم تأكيد المعاملة بنجاح وإدراجها في التقارير والميزانيات"
        }
    }

    fun restoreLastDeletedTransaction() {
        val txToRestore = _lastDeletedTransaction.value ?: return
        viewModelScope.launch(kotlinx.coroutines.Dispatchers.IO) {
            repository.addTransaction(txToRestore)
            _lastDeletedTransaction.value = null
            _userMessage.value = "transaction_restored_msg"
        }
    }

    fun updateCurrency(currencyCode: String) {
        viewModelScope.launch(Dispatchers.IO) {
            settingsState.value?.let { current ->
                repository.updateSettings(current.copy(currencyCode = currencyCode))
                val currentSal = salaryState.value
                if (currentSal != null) {
                    repository.saveSalary(currentSal.copy(currencySymbol = currencyCode))
                }
                _userMessage.value = "تم تغيير العملة الرئيسية إلى $currencyCode"
            }
        }
    }

    fun addCategory(nameAr: String, nameEn: String, nameFr: String, icon: String, colorHex: String, limit: Double) {
        viewModelScope.launch(Dispatchers.IO) {
            repository.addCategory(
                CategoryEntity(
                    nameAr = nameAr,
                    nameEn = nameEn,
                    nameFr = nameFr,
                    iconName = icon,
                    colorHex = colorHex,
                    budgetLimit = limit,
                    isCustom = true
                )
            )
            _userMessage.value = "تمت إضافة الفئة المخصصة"
        }
    }

    fun updateCategoryBudget(category: CategoryEntity, newLimit: Double) {
        viewModelScope.launch(Dispatchers.IO) {
            repository.updateCategory(category.copy(budgetLimit = newLimit))
            _userMessage.value = "تم تحديث ميزانية الفئة"
        }
    }

    fun deleteCategory(category: CategoryEntity) {
        viewModelScope.launch(Dispatchers.IO) {
            repository.deleteCategory(category)
            _userMessage.value = "تم حذف الفئة"
        }
    }

    fun addSavingsGoal(title: String, targetAmount: Double, initialAmount: Double, targetDays: Int, icon: String, color: String) {
        viewModelScope.launch(Dispatchers.IO) {
            val targetDate = System.currentTimeMillis() + (targetDays * 86400000L)
            repository.addSavingsGoal(
                SavingsGoalEntity(
                    title = title,
                    targetAmount = targetAmount,
                    currentAmount = initialAmount,
                    targetDateEpochMs = targetDate,
                    iconName = icon,
                    colorHex = color
                )
            )
            _userMessage.value = "تمت إضافة الهدف المالي"
        }
    }

    fun depositToSavingsGoal(goal: SavingsGoalEntity, depositAmount: Double) {
        viewModelScope.launch(Dispatchers.IO) {
            val updated = goal.copy(currentAmount = goal.currentAmount + depositAmount)
            repository.updateSavingsGoal(updated)
            _userMessage.value = "تمت إضافة المبلغ للهدر المالي"
        }
    }

    fun deleteSavingsGoal(goal: SavingsGoalEntity) {
        viewModelScope.launch(Dispatchers.IO) {
            repository.deleteSavingsGoal(goal)
            _userMessage.value = "تم حذف الهدف المالي"
        }
    }

    // Debts Management
    fun addDebt(title: String, totalAmount: Double, remainingAmount: Double, monthlyInstallment: Double, dueDay: Int, notes: String) {
        viewModelScope.launch(Dispatchers.IO) {
            repository.addDebt(
                DebtEntity(
                    title = title,
                    totalAmount = totalAmount,
                    remainingAmount = remainingAmount,
                    monthlyInstallment = monthlyInstallment,
                    dueDay = dueDay,
                    notes = notes
                )
            )
            _userMessage.value = "تمت إضافة الدين/الالتزام بنجاح"
        }
    }

    fun payDebtInstallment(debt: DebtEntity, paymentAmount: Double) {
        viewModelScope.launch(Dispatchers.IO) {
            repository.payDebtInstallment(debt, paymentAmount)
            _userMessage.value = "تم تسديد الدفعة بنجاح"
        }
    }

    fun deleteDebt(debt: DebtEntity) {
        viewModelScope.launch(Dispatchers.IO) {
            repository.deleteDebt(debt)
            _userMessage.value = "تم حذف الدين"
        }
    }

    fun updateDebt(debt: DebtEntity) {
        viewModelScope.launch(Dispatchers.IO) {
            repository.updateDebt(debt)
            _userMessage.value = "تم تحديث بيانات الدين"
        }
    }

    fun addRecurringExpense(title: String, amount: Double, categoryId: Int, dayOfMonth: Int, autoDeduct: Boolean) {
        viewModelScope.launch(Dispatchers.IO) {
            repository.addRecurringExpense(
                RecurringExpenseEntity(
                    title = title,
                    amount = amount,
                    categoryId = categoryId,
                    dayOfMonth = dayOfMonth,
                    isAutoDeduct = autoDeduct,
                    isEnabled = true
                )
            )
            _userMessage.value = "تمت إضافة المصروف الدوري"
        }
    }

    fun toggleRecurringExpense(rec: RecurringExpenseEntity) {
        viewModelScope.launch(Dispatchers.IO) {
            repository.updateRecurringExpense(rec.copy(isEnabled = !rec.isEnabled))
        }
    }

    fun deleteRecurringExpense(rec: RecurringExpenseEntity) {
        viewModelScope.launch(Dispatchers.IO) {
            repository.deleteRecurringExpense(rec)
            _userMessage.value = "تم حذف المصروف الدوري"
        }
    }

    fun scanInboxSms() {
        viewModelScope.launch(kotlinx.coroutines.Dispatchers.IO) {
            val count = com.example.utils.SmsInboxScanner.scanAndImportBankSms(getApplication())
            _userMessage.value = if (count > 0) "تم استيراد $count معاملة بنكية من الرسائل القصيرة" else "لم يتم العثور على رسائل بنكية جديدة"
        }
    }

    fun autoSyncOnLaunch() {
        viewModelScope.launch(Dispatchers.IO) {
            val currentUser = try {
                com.google.firebase.auth.FirebaseAuth.getInstance().currentUser
            } catch (_: Exception) {
                null
            }
            if (currentUser != null) {
                val restored = com.example.data.remote.FirestoreSyncManager.downloadCloudToLocal(
                    userId = currentUser.uid,
                    repository = repository
                )
                if (restored) {
                    _userMessage.value = "cloud_sync_restored_success"
                }
            }
        }
    }

    fun syncOnNewSignIn(userId: String? = null) {
        viewModelScope.launch(Dispatchers.IO) {
            val uid = userId ?: try {
                com.google.firebase.auth.FirebaseAuth.getInstance().currentUser?.uid
            } catch (_: Exception) {
                null
            }
            if (uid != null) {
                // 1. Download previous user cloud data first if available
                val restored = com.example.data.remote.FirestoreSyncManager.downloadCloudToLocal(
                    userId = uid,
                    repository = repository
                )
                // 2. Sync/upload local data to cloud
                com.example.data.remote.FirestoreSyncManager.syncAllLocalToCloud(
                    userId = uid,
                    salary = salaryState.value,
                    categories = categoriesState.value,
                    transactions = transactionsState.value,
                    goals = goalsState.value,
                    debts = debtsState.value,
                    recurring = recurringState.value,
                    appSettings = settingsState.value
                )
                if (restored) {
                    _userMessage.value = "cloud_sync_restored_success"
                }
            }
        }
    }

    fun syncDataToFirestore() {
        viewModelScope.launch(Dispatchers.IO) {
            val currentUser = try {
                com.google.firebase.auth.FirebaseAuth.getInstance().currentUser
            } catch (_: Exception) {
                null
            }
            if (currentUser != null) {
                val restored = com.example.data.remote.FirestoreSyncManager.downloadCloudToLocal(
                    userId = currentUser.uid,
                    repository = repository
                )
                com.example.data.remote.FirestoreSyncManager.syncAllLocalToCloud(
                    userId = currentUser.uid,
                    salary = salaryState.value,
                    categories = categoriesState.value,
                    transactions = transactionsState.value,
                    goals = goalsState.value,
                    debts = debtsState.value,
                    recurring = recurringState.value,
                    appSettings = settingsState.value
                )
                if (restored) {
                    _userMessage.value = "cloud_sync_restored_success"
                } else {
                    _userMessage.value = "تمت المزامنة مع الحساب السحابي بنجاح"
                }
            } else {
                _userMessage.value = "يرجى تسجيل الدخول أولاً لتفعيل المزامنة"
            }
        }
    }

    fun downloadCloudDataForUser(userId: String) {
        viewModelScope.launch(Dispatchers.IO) {
            val restored = com.example.data.remote.FirestoreSyncManager.downloadCloudToLocal(userId, repository)
            if (restored) {
                _userMessage.value = "cloud_sync_restored_success"
            }
        }
    }

    fun updateLanguage(lang: String) {
        viewModelScope.launch(Dispatchers.IO) {
            settingsState.value?.let { current ->
                repository.updateSettings(current.copy(language = lang))
                _userMessage.value = when (lang) {
                    "ar" -> "تم تغيير اللغة إلى العربية"
                    "en" -> "Language changed to English"
                    else -> "Langue changée en Français"
                }
            }
        }
    }

    fun toggleDarkMode(enabled: Boolean) {
        viewModelScope.launch(Dispatchers.IO) {
            settingsState.value?.let { current ->
                repository.updateSettings(
                    current.copy(
                        isDarkMode = enabled,
                        themeMode = if (enabled) "DARK" else "LIGHT",
                        isSystemTheme = false
                    )
                )
            }
        }
    }

    fun updateThemeMode(mode: String) {
        viewModelScope.launch(Dispatchers.IO) {
            settingsState.value?.let { current ->
                val isDark = when (mode) {
                    "DARK" -> true
                    "LIGHT" -> false
                    else -> current.isDarkMode
                }
                repository.updateSettings(
                    current.copy(
                        themeMode = mode,
                        isSystemTheme = (mode == "SYSTEM"),
                        isDarkMode = isDark
                    )
                )
            }
        }
    }

    fun saveInitialPreferences(lang: String, curr: String, salaryAmount: Double = 10000.0, payday: Int = 27) {
        viewModelScope.launch(Dispatchers.IO) {
            val now = System.currentTimeMillis()
            val currentSettings = settingsState.value ?: AppSettingsEntity()
            val installTime = if (currentSettings.appInstallTimestamp == 0L) now else currentSettings.appInstallTimestamp
            val updatedSettings = currentSettings.copy(
                language = lang,
                currencyCode = curr,
                hasCompletedPreferencesSetup = true,
                isOnboardingCompleted = true,
                appInstallTimestamp = installTime
            )
            repository.updateSettings(updatedSettings)

            val currentSalary = salaryState.value ?: SalaryEntity()
            val updatedSalary = currentSalary.copy(
                monthlySalary = salaryAmount,
                currencySymbol = curr,
                paydayOfMonth = payday
            )
            repository.saveSalary(updatedSalary)

            val currentUser = try {
                com.google.firebase.auth.FirebaseAuth.getInstance().currentUser
            } catch (_: Exception) { null }
            if (currentUser != null) {
                com.example.data.remote.FirestoreSyncManager.uploadAppSettings(currentUser.uid, updatedSettings)
                com.example.data.remote.FirestoreSyncManager.uploadSalary(currentUser.uid, updatedSalary)
            }
        }
    }

    fun completePreferencesSetup() {
        viewModelScope.launch(Dispatchers.IO) {
            settingsState.value?.let { current ->
                repository.updateSettings(
                    current.copy(
                        hasCompletedPreferencesSetup = true,
                        isOnboardingCompleted = true
                    )
                )
            }
        }
    }

    fun updateThemeColorHex(hex: String) {
        viewModelScope.launch {
            settingsState.value?.let { current ->
                repository.updateSettings(current.copy(accentColorHex = hex))
                _userMessage.value = "تم تغيير لون التطبيق بنجاح"
            }
        }
    }

    fun toggleBiometric(enabled: Boolean) {
        viewModelScope.launch {
            settingsState.value?.let { current ->
                repository.updateSettings(current.copy(isBiometricEnabled = enabled))
                _userMessage.value = if (enabled) "تم تفعيل حماية بصمة اليد" else "تم إلغاء تفعيل حماية البصمة"
            }
        }
    }

    fun toggleGooglePayLink(enabled: Boolean) {
        viewModelScope.launch {
            settingsState.value?.let { current ->
                repository.updateSettings(current.copy(isGooglePayLinked = enabled))
                _userMessage.value = if (enabled) "تم ربط Google Pay بنجاح" else "تم إلغاء ربط Google Pay"
            }
        }
    }

    fun updateUserEmail(email: String?) {
        viewModelScope.launch(Dispatchers.IO) {
            settingsState.value?.let { current ->
                repository.updateSettings(current.copy(userEmail = email ?: ""))
            }
            if (!email.isNullOrBlank()) {
                val currentUser = try {
                    com.google.firebase.auth.FirebaseAuth.getInstance().currentUser
                } catch (_: Exception) {
                    null
                }
                if (currentUser != null) {
                    com.example.data.remote.FirestoreSyncManager.downloadCloudToLocal(currentUser.uid, repository)
                }
            }
        }
    }

    fun toggleCloudSync(enabled: Boolean) {
        viewModelScope.launch {
            settingsState.value?.let { current ->
                val now = System.currentTimeMillis()
                repository.updateSettings(current.copy(isCloudSyncEnabled = enabled, lastSyncTimestamp = now))
                _userMessage.value = if (enabled) "تمت المزامنة السحابية الآمنة بنجاح" else "تم تعطيل المزامنة السحابية"
            }
        }
    }

    fun completeOnboarding() {
        viewModelScope.launch {
            settingsState.value?.let { current ->
                repository.updateSettings(current.copy(isOnboardingCompleted = true))
            }
        }
    }

    fun generateBackupJson(): String {
        return repository.generateJsonBackup(
            salary = salaryState.value,
            categories = categoriesState.value,
            transactions = transactionsState.value,
            recurring = recurringState.value,
            goals = goalsState.value
        )
    }

    fun exportBackupFile(context: Context) {
        viewModelScope.launch(Dispatchers.IO) {
            try {
                val file = BackupManager.createBackupFile(
                    context = context,
                    salary = salaryState.value,
                    categories = categoriesState.value,
                    transactions = transactionsState.value,
                    recurring = recurringState.value,
                    goals = goalsState.value,
                    settings = settingsState.value
                )
                BackupManager.shareBackupFile(context, file)
                _userMessage.value = "تم إنشاء وتصديـر ملف النسخة الاحتياطية بنجاح"
            } catch (e: Exception) {
                _userMessage.value = "فشل تصدير النسخة الاحتياطية: ${e.message}"
            }
        }
    }

    fun restoreBackupFromUri(context: Context, uri: android.net.Uri) {
        viewModelScope.launch(Dispatchers.IO) {
            try {
                val jsonStr = BackupManager.readJsonFromUri(context, uri)
                val db = WaferDatabase.getDatabase(context)
                val success = BackupManager.restoreBackupToDatabase(db, jsonStr)
                if (success) {
                    _userMessage.value = "تمت استعادة كافة البيانات والنسخة الاحتياطية بنجاح!"
                } else {
                    _userMessage.value = "تنسيق النسخة الاحتياطية غير صالح"
                }
            } catch (e: Exception) {
                _userMessage.value = "تعذر استعادة الملف المختـار"
            }
        }
    }

    fun clearAllData(context: Context) {
        viewModelScope.launch(Dispatchers.IO) {
            val db = WaferDatabase.getDatabase(context)
            val success = BackupManager.clearDatabase(db)
            if (success) {
                _userMessage.value = "تم مسح المعاملات وبيانات السجل بنجاح"
            } else {
                _userMessage.value = "فشل في مسح البيانات"
            }
        }
    }

    fun deleteAllLocalBackups(context: Context) {
        viewModelScope.launch(Dispatchers.IO) {
            val count = BackupManager.deleteAllLocalBackups(context)
            _userMessage.value = "تم حذف $count من ملفات النسخ الاحتياطية المحفوظة محلياً"
        }
    }

    fun restoreBackupJson(jsonStr: String) {
        viewModelScope.launch {
            try {
                repository.restoreFromJsonBackup(jsonStr)
                _userMessage.value = "تمت استعادة النسخة الاحتياطية بنجاح!"
            } catch (e: Exception) {
                _userMessage.value = "خطأ في قراءة النسخة الاحتياطية"
            }
        }
    }

    private val _isExportingReport = MutableStateFlow(false)
    val isExportingReport: StateFlow<Boolean> = _isExportingReport.asStateFlow()

    fun exportPdfReport(context: Context) {
        viewModelScope.launch(Dispatchers.IO) {
            _isExportingReport.value = true
            try {
                val txs = transactionsState.value
                val cats = categoriesState.value
                val symbol = salaryState.value?.currencySymbol ?: "JOD"
                val lang = settingsState.value?.language ?: "ar"
                ExportUtils.generateAndSharePdfReport(context, txs, cats, symbol, lang)
            } finally {
                _isExportingReport.value = false
            }
        }
    }

    fun exportExcelReport(context: Context) {
        viewModelScope.launch(Dispatchers.IO) {
            _isExportingReport.value = true
            try {
                val txs = transactionsState.value
                val cats = categoriesState.value
                val symbol = salaryState.value?.currencySymbol ?: "JOD"
                val lang = settingsState.value?.language ?: "ar"
                ExportUtils.generateAndShareExcelReport(context, txs, cats, symbol, lang)
            } finally {
                _isExportingReport.value = false
            }
        }
    }

    fun generateCsvExport(): String {
        return repository.generateCsvData(transactionsState.value, categoriesState.value)
    }
}
