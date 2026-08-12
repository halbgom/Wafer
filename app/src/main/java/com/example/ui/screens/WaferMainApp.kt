package com.example.ui.screens

import android.widget.Toast
import androidx.compose.animation.Crossfade
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.Category
import androidx.compose.material.icons.filled.CloudDone
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.LightMode
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Payment
import androidx.compose.material.icons.filled.ReceiptLong
import androidx.compose.material.icons.filled.Savings
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.res.painterResource
import com.example.R
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.viewmodel.MainViewModel
import com.example.utils.ExportUtils
import com.example.utils.LocalizationUtils

enum class NavigationTab {
    DASHBOARD,
    ANALYTICS,
    SETTINGS
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WaferMainApp(
    viewModel: MainViewModel,
    userEmail: String?,
    onGoogleSignInClick: () -> Unit
) {
    val context = LocalContext.current
    val salaryState by viewModel.salaryState.collectAsState()
    val categoriesState by viewModel.categoriesState.collectAsState()
    val transactionsState by viewModel.transactionsState.collectAsState()
    val filteredTransactions by viewModel.filteredTransactions.collectAsState()
    val goalsState by viewModel.goalsState.collectAsState()
    val debtsState by viewModel.debtsState.collectAsState()
    val settingsState by viewModel.settingsState.collectAsState()
    val budgetAlerts by viewModel.budgetAlerts.collectAsState()
    val filterState by viewModel.filterState.collectAsState()
    val isUnlocked by viewModel.isUnlocked.collectAsState()
    val userMessage by viewModel.userMessage.collectAsState()

    val currentSalaryCycle by viewModel.currentSalaryCycle.collectAsStateWithLifecycle()
    val availableSalaryCycles by viewModel.availableSalaryCycles.collectAsStateWithLifecycle()
    val selectedCycleOffset by viewModel.selectedCycleOffset.collectAsStateWithLifecycle()
    val cycleTransactions by viewModel.cycleTransactions.collectAsStateWithLifecycle()

    val lastDeletedTransaction by viewModel.lastDeletedTransaction.collectAsState()
    val isExportingReport by viewModel.isExportingReport.collectAsStateWithLifecycle()
    val isProUser by viewModel.isProUser.collectAsStateWithLifecycle()

    var selectedTab by remember { mutableStateOf(NavigationTab.DASHBOARD) }
    var analyticsSubTab by remember { mutableIntStateOf(0) }
    var showPaywallDialog by remember { mutableStateOf(false) }
    var paywallFeatureTitle by remember { mutableStateOf<String?>(null) }
    val snackbarHostState = remember { SnackbarHostState() }

    val currentLang = settingsState?.language ?: "ar"
    val currSymbol = settingsState?.currencyCode ?: salaryState?.currencySymbol ?: "JOD"

    LaunchedEffect(userMessage) {
        userMessage?.let { rawMsg ->
            val displayMsg = LocalizationUtils.getString(rawMsg, currentLang)
            if (rawMsg == "transaction_deleted_msg" && lastDeletedTransaction != null) {
                val actionLabelText = LocalizationUtils.getString("undo_delete", currentLang)
                val result = snackbarHostState.showSnackbar(
                    message = displayMsg,
                    actionLabel = actionLabelText,
                    duration = androidx.compose.material3.SnackbarDuration.Short
                )
                if (result == androidx.compose.material3.SnackbarResult.ActionPerformed) {
                    viewModel.restoreLastDeletedTransaction()
                }
            } else {
                snackbarHostState.showSnackbar(displayMsg)
            }
            viewModel.clearUserMessage()
        }
    }

    val smsPermissionLauncher = androidx.activity.compose.rememberLauncherForActivityResult(
        contract = androidx.activity.result.contract.ActivityResultContracts.RequestMultiplePermissions()
    ) { permissions ->
        val receiveGranted = permissions[android.Manifest.permission.RECEIVE_SMS] ?: false
        val readGranted = permissions[android.Manifest.permission.READ_SMS] ?: false
        if (receiveGranted || readGranted) {
            viewModel.scanInboxSms()
        }
    }

    androidx.compose.runtime.LaunchedEffect(Unit) {
        smsPermissionLauncher.launch(
            arrayOf(
                android.Manifest.permission.RECEIVE_SMS,
                android.Manifest.permission.READ_SMS
            )
        )
    }

    val isOnboardingDone = settingsState?.isOnboardingCompleted ?: false
    val isBiometricOn = settingsState?.isBiometricEnabled ?: false
    val isDark = settingsState?.isDarkMode ?: true

    val isGuestMode = settingsState?.isGuestMode ?: false
    val isDailyNotificationEnabled = settingsState?.isDailyNotificationEnabled ?: false
    val notificationTimeHour = settingsState?.notificationTimeHour ?: 21
    val notificationTimeMinute = settingsState?.notificationTimeMinute ?: 0

    var showGuestExitDialog by remember { mutableStateOf(false) }

    val firebaseUser = try {
        if (com.google.firebase.FirebaseApp.getApps(context).isNotEmpty()) {
            com.google.firebase.auth.FirebaseAuth.getInstance().currentUser
        } else {
            null
        }
    } catch (_: Exception) {
        null
    }
    val isUserLoggedIn = (!userEmail.isNullOrBlank() || firebaseUser != null) || isGuestMode

    val currentUid = firebaseUser?.uid
    LaunchedEffect(currentUid) {
        if (!currentUid.isNullOrBlank() && !isGuestMode) {
            viewModel.syncOnNewSignIn(currentUid)
        }
    }

    // Handle Back Press in Guest Mode to warn user before exit
    if (isGuestMode) {
        androidx.activity.compose.BackHandler {
            showGuestExitDialog = true
        }
    }

    if (showGuestExitDialog) {
        androidx.compose.material3.AlertDialog(
            onDismissRequest = { showGuestExitDialog = false },
            title = {
                Text(
                    text = LocalizationUtils.getString("guest_exit_dialog_title", currentLang),
                    fontWeight = FontWeight.Bold
                )
            },
            text = {
                Text(
                    text = LocalizationUtils.getString("guest_exit_dialog_desc", currentLang)
                )
            },
            confirmButton = {
                androidx.compose.material3.Button(
                    onClick = {
                        showGuestExitDialog = false
                        onGoogleSignInClick()
                    }
                ) {
                    Text(LocalizationUtils.getString("guest_exit_signin_btn", currentLang))
                }
            },
            dismissButton = {
                Row {
                    androidx.compose.material3.OutlinedButton(
                        onClick = {
                            showGuestExitDialog = false
                            (context as? android.app.Activity)?.finish()
                        }
                    ) {
                        Text(LocalizationUtils.getString("guest_exit_exit_btn", currentLang))
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    androidx.compose.material3.TextButton(
                        onClick = { showGuestExitDialog = false }
                    ) {
                        Text(LocalizationUtils.getString("guest_exit_cancel_btn", currentLang))
                    }
                }
            }
        )
    }

    // 1. Mandatory Google Sign In Gate
    if (!isUserLoggedIn) {
        GoogleLoginGateScreen(
            currentLanguage = currentLang,
            onGoogleSignInClick = onGoogleSignInClick,
            onContinueAsGuest = { viewModel.enableGuestMode() }
        )
        return
    }

    // 2. Initial Preferences Setup Screen Gate (Language, Currency, Salary & Payday Selection)
    val hasCompletedPreferencesSetup = settingsState?.hasCompletedPreferencesSetup ?: false
    if (!hasCompletedPreferencesSetup) {
        PreferencesSetupScreen(
            initialLanguage = currentLang,
            initialCurrency = currSymbol,
            initialSalary = salaryState?.monthlySalary ?: 10000.0,
            initialPayday = salaryState?.paydayOfMonth ?: 27,
            onSavePreferences = { lang, curr, salary, payday ->
                viewModel.saveInitialPreferences(lang, curr, salary, payday)
            }
        )
        return
    }

    // 3. Onboarding Gate (Auto-skipped if isOnboardingDone is true)
    if (!isOnboardingDone) {
        OnboardingScreen(
            currentLanguage = currentLang,
            isUserLoggedIn = isUserLoggedIn,
            onCompleteOnboarding = { viewModel.completeOnboarding() },
            onGoogleSignInClick = {
                onGoogleSignInClick()
                viewModel.completeOnboarding()
            }
        )
        return
    }

    // Biometric Security Lock Gate
    if (isBiometricOn && !isUnlocked) {
        BiometricLockScreen(
            currentLanguage = currentLang,
            onUnlockSuccess = { viewModel.unlockApp() }
        )
        return
    }

    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            TopAppBar(
                title = {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Image(
                            painter = painterResource(id = R.drawable.ic_launcher_foreground),
                            contentDescription = "شعار التطبيق",
                            modifier = Modifier
                                .size(36.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .background(MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.2f)),
                            colorFilter = ColorFilter.tint(MaterialTheme.colorScheme.primary)
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Text(
                            text = "وَفِّر - WAFER",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                },
                actions = {
                    // Cloud sync icon
                    IconButton(onClick = { viewModel.toggleCloudSync(true) }) {
                        Icon(
                            imageVector = Icons.Default.CloudDone,
                            contentDescription = "Cloud Sync",
                            tint = Color(0xFF10B981)
                        )
                    }

                    // Lock icon
                    if (isBiometricOn) {
                        IconButton(onClick = { viewModel.lockApp() }) {
                            Icon(
                                imageVector = Icons.Default.Lock,
                                contentDescription = "Lock",
                                tint = MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }

                    // Dark/Light toggle icon
                    IconButton(onClick = { viewModel.toggleDarkMode(!isDark) }) {
                        Icon(
                            imageVector = if (isDark) Icons.Default.LightMode else Icons.Default.DarkMode,
                            contentDescription = "Theme Toggle",
                            tint = MaterialTheme.colorScheme.onSurface
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background
                )
            )
        },
        bottomBar = {
            NavigationBar(
                containerColor = MaterialTheme.colorScheme.surface,
                tonalElevation = 8.dp
            ) {
                NavigationBarItem(
                    selected = selectedTab == NavigationTab.DASHBOARD,
                    onClick = { selectedTab = NavigationTab.DASHBOARD },
                    icon = { Icon(Icons.Default.Home, contentDescription = LocalizationUtils.getString("tab_home", currentLang)) },
                    label = { Text(LocalizationUtils.getString("tab_home", currentLang), style = MaterialTheme.typography.labelSmall) },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = MaterialTheme.colorScheme.primary,
                        selectedTextColor = MaterialTheme.colorScheme.primary,
                        indicatorColor = MaterialTheme.colorScheme.primaryContainer
                    )
                )

                NavigationBarItem(
                    selected = selectedTab == NavigationTab.ANALYTICS,
                    onClick = {
                        analyticsSubTab = 0
                        selectedTab = NavigationTab.ANALYTICS
                    },
                    icon = { Icon(Icons.Default.BarChart, contentDescription = LocalizationUtils.getString("tab_analytics", currentLang)) },
                    label = { Text(LocalizationUtils.getString("tab_analytics", currentLang), style = MaterialTheme.typography.labelSmall) },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = MaterialTheme.colorScheme.primary,
                        selectedTextColor = MaterialTheme.colorScheme.primary,
                        indicatorColor = MaterialTheme.colorScheme.primaryContainer
                    )
                )

                NavigationBarItem(
                    selected = selectedTab == NavigationTab.SETTINGS,
                    onClick = { selectedTab = NavigationTab.SETTINGS },
                    icon = { Icon(Icons.Default.Settings, contentDescription = LocalizationUtils.getString("tab_settings", currentLang)) },
                    label = { Text(LocalizationUtils.getString("tab_settings", currentLang), style = MaterialTheme.typography.labelSmall) },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = MaterialTheme.colorScheme.primary,
                        selectedTextColor = MaterialTheme.colorScheme.primary,
                        indicatorColor = MaterialTheme.colorScheme.primaryContainer
                    )
                )
            }
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .background(MaterialTheme.colorScheme.background)
        ) {
            Crossfade(targetState = selectedTab, label = "TabSwitch") { tab ->
                val currSymbol = salaryState?.currencySymbol ?: "ر.س"

                when (tab) {
                    NavigationTab.DASHBOARD -> DashboardScreen(
                        salarySetting = salaryState,
                        categories = categoriesState,
                        transactions = cycleTransactions,
                        budgetAlerts = budgetAlerts,
                        currentLanguage = currentLang,
                        currentSalaryCycle = currentSalaryCycle,
                        availableSalaryCycles = availableSalaryCycles,
                        selectedCycleOffset = selectedCycleOffset,
                        onSelectSalaryCycle = { offset -> viewModel.selectSalaryCycleOffset(offset) },
                        onUpdateSalary = { amount, currency, payday ->
                            viewModel.updateSalary(amount, currency, payday)
                        },
                        onAddTransaction = { title, amount, catId, type, method, notes ->
                            viewModel.addTransaction(title, amount, catId, type, method, notes)
                        },
                        onDeleteTransaction = { tx ->
                            viewModel.deleteTransaction(tx)
                        },
                        onUpdateTransaction = { tx ->
                            viewModel.updateTransaction(tx)
                        },
                        onScanSms = {
                            smsPermissionLauncher.launch(
                                arrayOf(
                                    android.Manifest.permission.RECEIVE_SMS,
                                    android.Manifest.permission.READ_SMS
                                )
                            )
                        },
                        onNavigateToTransactions = {
                            analyticsSubTab = 3
                            selectedTab = NavigationTab.ANALYTICS
                        },
                        onNavigateToCategories = {
                            analyticsSubTab = 1
                            selectedTab = NavigationTab.ANALYTICS
                        },
                        onNavigateToGoals = {
                            analyticsSubTab = 2
                            selectedTab = NavigationTab.ANALYTICS
                        },
                        onNavigateToDebts = {
                            analyticsSubTab = 4
                            selectedTab = NavigationTab.ANALYTICS
                        },
                        debts = debtsState,
                        isProUser = isProUser,
                        appliedPromoCode = settingsState?.appliedPromoCode ?: ""
                    )

                    NavigationTab.ANALYTICS -> AnalyticsScreen(
                        salarySetting = salaryState,
                        categories = categoriesState,
                        transactions = transactionsState,
                        filteredTransactions = filteredTransactions,
                        goals = goalsState,
                        debts = debtsState,
                        filterState = filterState,
                        currencySymbol = currSymbol,
                        currentLanguage = currentLang,
                        initialSubTab = analyticsSubTab,
                        isProUser = isProUser,
                        appliedPromoCode = settingsState?.appliedPromoCode ?: "",
                        onOpenPaywall = {
                            paywallFeatureTitle = LocalizationUtils.getString("pro_feature_ai", currentLang)
                            showPaywallDialog = true
                        },
                        onQueryChange = { q -> viewModel.setFilterQuery(q) },
                        onCategoryFilterChange = { catId -> viewModel.setFilterCategory(catId) },
                        onPaymentMethodFilterChange = { method -> viewModel.setFilterPaymentMethod(method) },
                        onResetFilters = { viewModel.resetFilters() },
                        onDeleteTransaction = { tx -> viewModel.deleteTransaction(tx) },
                        onDeleteTransactions = { list -> viewModel.deleteTransactions(list) },
                        onConfirmSmsTransaction = { tx -> viewModel.confirmSmsTransaction(tx) },
                        onUpdateTransaction = { tx -> viewModel.updateTransaction(tx) },
                        onAddCategory = { nameAr, nameEn, nameFr, icon, colorHex, limit ->
                            viewModel.addCategory(nameAr, nameEn, nameFr, icon, colorHex, limit)
                        },
                        onUpdateBudgetLimit = { cat, newLimit ->
                            viewModel.updateCategoryBudget(cat, newLimit)
                        },
                        onDeleteCategory = { cat ->
                            viewModel.deleteCategory(cat)
                        },
                        onAddGoal = { title, target, current, days, icon, color ->
                            viewModel.addSavingsGoal(title, target, current, days, icon, color)
                        },
                        onDepositToGoal = { goal, deposit ->
                            viewModel.depositToSavingsGoal(goal, deposit)
                        },
                        onDeleteGoal = { goal ->
                            viewModel.deleteSavingsGoal(goal)
                        },
                        onAddDebt = { title, total, remaining, installment, dueDay, notes ->
                            viewModel.addDebt(title, total, remaining, installment, dueDay, notes)
                        },
                        onPayDebtInstallment = { debt, amount ->
                            viewModel.payDebtInstallment(debt, amount)
                        },
                        onDeleteDebt = { debt ->
                            viewModel.deleteDebt(debt)
                        }
                    )

                    NavigationTab.SETTINGS -> SettingsScreen(
                        userEmail = userEmail,
                        isBiometricEnabled = isBiometricOn,
                        currentLanguage = currentLang,
                        currentThemeColorHex = settingsState?.accentColorHex ?: "#10B981",
                        currentThemeMode = settingsState?.themeMode ?: "SYSTEM",
                        currentCurrencyCode = settingsState?.currencyCode ?: salaryState?.currencySymbol ?: "JOD",
                        salarySetting = salaryState,
                        isProUser = isProUser,
                        appliedPromoCode = settingsState?.appliedPromoCode ?: "",
                        isGuestMode = isGuestMode,
                        isDailyNotificationEnabled = isDailyNotificationEnabled,
                        notificationTimeHour = notificationTimeHour,
                        notificationTimeMinute = notificationTimeMinute,
                        onToggleBiometric = { viewModel.toggleBiometric(it) },
                        onChangeLanguage = { viewModel.updateLanguage(it) },
                        onChangeThemeColor = { viewModel.updateThemeColorHex(it) },
                        onChangeThemeMode = { viewModel.updateThemeMode(it) },
                        onChangeCurrency = { viewModel.updateCurrency(it) },
                        onUpdateSalary = { amount, currency, payday ->
                            viewModel.updateSalary(amount, currency, payday)
                        },
                        onGoogleSignInClick = onGoogleSignInClick,
                        onScanSms = {
                            if (isProUser) {
                                smsPermissionLauncher.launch(
                                    arrayOf(
                                        android.Manifest.permission.RECEIVE_SMS,
                                        android.Manifest.permission.READ_SMS
                                    )
                                )
                            } else {
                                paywallFeatureTitle = LocalizationUtils.getString("pro_feature_sms", currentLang)
                                showPaywallDialog = true
                            }
                        },
                        onExportBackupJson = { viewModel.generateBackupJson() },
                        onImportBackupJson = { viewModel.restoreBackupJson(it) },
                        onExportBackupFile = { viewModel.exportBackupFile(context) },
                        onRestoreBackupUri = { uri -> viewModel.restoreBackupFromUri(context, uri) },
                        onClearData = { viewModel.clearAllData(context) },
                        onDeleteLocalBackups = { viewModel.deleteAllLocalBackups(context) },
                        onExportPdfReport = {
                            if (isProUser) {
                                viewModel.exportPdfReport(context)
                            } else {
                                paywallFeatureTitle = LocalizationUtils.getString("pro_feature_reports", currentLang)
                                showPaywallDialog = true
                            }
                        },
                        onExportExcelReport = {
                            if (isProUser) {
                                viewModel.exportExcelReport(context)
                            } else {
                                paywallFeatureTitle = LocalizationUtils.getString("pro_feature_reports", currentLang)
                                showPaywallDialog = true
                            }
                        },
                        onApplyPromoCode = { code -> viewModel.applyPromoCode(code) },
                        onOpenPaywall = {
                            paywallFeatureTitle = null
                            showPaywallDialog = true
                        },
                        onToggleDailyNotification = { enabled ->
                            viewModel.toggleDailyNotification(enabled, context)
                        },
                        onUpdateNotificationTime = { hour, minute ->
                            viewModel.updateNotificationTime(hour, minute, context)
                        },
                        onSyncCloudData = {
                            viewModel.syncDataToFirestore()
                        },
                        isExporting = isExportingReport
                    )
                }
            }

            if (showPaywallDialog) {
                com.example.ui.components.ProPaywallDialog(
                    currentLanguage = currentLang,
                    featureTitle = paywallFeatureTitle,
                    onDismiss = { showPaywallDialog = false },
                    onPurchasePro = {
                        viewModel.activateProVersion("IN_APP_PURCHASE")
                        showPaywallDialog = false
                    },
                    onApplyPromoCode = { code ->
                        viewModel.applyPromoCode(code)
                    }
                )
            }
        }
    }
}
