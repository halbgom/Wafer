package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.AccountBalance
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CalendarToday
import androidx.compose.material.icons.filled.Category
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Receipt
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.Savings
import androidx.compose.material.icons.filled.Sms
import androidx.compose.material.icons.filled.TrendingUp
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Divider
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.SwipeToDismissBox
import androidx.compose.material3.SwipeToDismissBoxValue
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberSwipeToDismissBoxState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import com.example.data.local.entities.CategoryEntity
import com.example.data.local.entities.DebtEntity
import com.example.data.local.entities.PaymentMethod
import com.example.data.local.entities.SalaryEntity
import com.example.data.local.entities.TransactionEntity
import com.example.data.local.entities.TransactionType
import com.example.ui.components.AdBannerComponent
import com.example.ui.components.BudgetAlertBanner
import com.example.ui.components.EditTransactionDialog
import com.example.ui.components.EmptyStateGuide
import com.example.ui.viewmodel.BudgetAlert
import com.example.utils.LocalizationUtils
import com.example.utils.SalaryCycle
import com.example.utils.SalaryCycleUtils
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun DashboardScreen(
    salarySetting: SalaryEntity?,
    categories: List<CategoryEntity>,
    transactions: List<TransactionEntity>,
    budgetAlerts: List<BudgetAlert>,
    currentLanguage: String = "ar",
    debts: List<DebtEntity> = emptyList(),
    currentSalaryCycle: SalaryCycle? = null,
    availableSalaryCycles: List<SalaryCycle> = emptyList(),
    selectedCycleOffset: Int = 0,
    onSelectSalaryCycle: (Int) -> Unit = {},
    onUpdateSalary: (Double, String, Int) -> Unit,
    onAddTransaction: (String, Double, Int, TransactionType, PaymentMethod, String) -> Unit,
    onDeleteTransaction: (TransactionEntity) -> Unit,
    onUpdateTransaction: (TransactionEntity) -> Unit = {},
    onScanSms: () -> Unit,
    onNavigateToTransactions: () -> Unit,
    onNavigateToCategories: () -> Unit,
    onNavigateToGoals: () -> Unit,
    onNavigateToDebts: () -> Unit = {},
    isProUser: Boolean = false,
    appliedPromoCode: String? = null
) {
    fun getString(key: String): String = LocalizationUtils.getString(key, currentLanguage)

    var showEditSalaryDialog by remember { mutableStateOf(false) }
    var showAddTransactionDialog by remember { mutableStateOf(false) }
    var showCycleArchiveMenu by remember { mutableStateOf(false) }
    var transactionToEdit by remember { mutableStateOf<TransactionEntity?>(null) }

    val monthlySalary = salarySetting?.monthlySalary ?: 10000.0
    val payday = salarySetting?.paydayOfMonth ?: 27
    val currency = salarySetting?.currencySymbol ?: "ر.س"

    val activeCycle = currentSalaryCycle ?: SalaryCycleUtils.getSalaryCycle(payday = payday, offsetMonths = selectedCycleOffset)

    val totalIncomeThisMonth by remember(transactions) {
        derivedStateOf {
            transactions.filter { it.type == TransactionType.INCOME }.sumOf { it.amount }
        }
    }

    val totalExpenseThisMonth by remember(transactions) {
        derivedStateOf {
            transactions.filter { it.type == TransactionType.EXPENSE }.sumOf { it.amount }
        }
    }

    val totalMonthlyInstallments by remember(debts) {
        derivedStateOf {
            debts.filter { it.remainingAmount > 0 }.sumOf { it.monthlyInstallment }
        }
    }

    val totalAvailableIncome by remember(monthlySalary, totalIncomeThisMonth, totalMonthlyInstallments) {
        derivedStateOf { (monthlySalary + totalIncomeThisMonth - totalMonthlyInstallments).coerceAtLeast(0.0) }
    }

    val remainingBalance by remember(totalAvailableIncome, totalExpenseThisMonth) {
        derivedStateOf { totalAvailableIncome - totalExpenseThisMonth }
    }

    val spentPercentage by remember(totalAvailableIncome, totalExpenseThisMonth) {
        derivedStateOf {
            if (totalAvailableIncome <= 0) 0
            else ((totalExpenseThisMonth / totalAvailableIncome) * 100).coerceIn(0.0, 100.0).toInt()
        }
    }

    val daysRemainingInCycle = remember(activeCycle) {
        SalaryCycleUtils.getRemainingDaysInCycle(activeCycle)
    }

    val dailyAllowance by remember(remainingBalance, daysRemainingInCycle) {
        derivedStateOf {
            if (daysRemainingInCycle > 0 && remainingBalance > 0) remainingBalance / daysRemainingInCycle else 0.0
        }
    }

    Scaffold(
        floatingActionButton = {
            FloatingActionButton(
                onClick = { showAddTransactionDialog = true },
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary
            ) {
                Icon(imageVector = Icons.Default.Add, contentDescription = "Add Transaction")
            }
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item { Spacer(modifier = Modifier.height(8.dp)) }

            // Monthly Salary Cycle Selector & Previous Archive Bar
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f)
                    )
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            // Cycle Navigator Controls [<] [Label / Archive] [>]
                            IconButton(
                                onClick = { onSelectSalaryCycle(selectedCycleOffset + 1) }, // Newer / Current
                                enabled = selectedCycleOffset < 0
                            ) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                                    contentDescription = "Newer Cycle",
                                    tint = if (selectedCycleOffset < 0) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.3f)
                                )
                            }

                            // Active Cycle Label Box (Click to open past months archive)
                            Box {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(12.dp))
                                        .clickable { showCycleArchiveMenu = true }
                                        .background(MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.4f))
                                        .padding(horizontal = 12.dp, vertical = 8.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.CalendarToday,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        text = activeCycle.getLabel(currentLanguage),
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.onPrimaryContainer
                                    )
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Icon(
                                        imageVector = Icons.Default.History,
                                        contentDescription = "Past Months Archive",
                                        tint = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.size(16.dp)
                                    )
                                }

                                DropdownMenu(
                                    expanded = showCycleArchiveMenu,
                                    onDismissRequest = { showCycleArchiveMenu = false }
                                ) {
                                    Text(
                                        text = getString("dashboard_archive_title"),
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.Bold,
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                    Divider()
                                    availableSalaryCycles.forEach { cycle ->
                                        DropdownMenuItem(
                                            text = {
                                                Text(
                                                    text = cycle.getLabel(currentLanguage),
                                                    fontWeight = if (cycle.cycleIndex == selectedCycleOffset) FontWeight.Bold else FontWeight.Normal,
                                                    color = if (cycle.cycleIndex == selectedCycleOffset) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface
                                                )
                                            },
                                            onClick = {
                                                onSelectSalaryCycle(cycle.cycleIndex)
                                                showCycleArchiveMenu = false
                                            }
                                        )
                                    }
                                }
                            }

                            IconButton(
                                onClick = { onSelectSalaryCycle(selectedCycleOffset - 1) }, // Older / Past
                                enabled = selectedCycleOffset > -11
                            ) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Filled.KeyboardArrowLeft,
                                    contentDescription = "Older Cycle",
                                    tint = if (selectedCycleOffset > -11) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.3f)
                                )
                            }
                        }
                    }
                }
            }

            // Hero Balance Overview Card
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(26.dp),
                    elevation = CardDefaults.cardElevation(defaultElevation = 6.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(
                                Brush.linearGradient(
                                    listOf(
                                        MaterialTheme.colorScheme.primary,
                                        MaterialTheme.colorScheme.primary.copy(alpha = 0.85f),
                                        MaterialTheme.colorScheme.secondary
                                    )
                                )
                            )
                            .padding(20.dp)
                    ) {
                        Column {
                            // Top Row: Label & Edit Salary Icon
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = getString("dashboard_remaining_salary"),
                                    style = MaterialTheme.typography.labelLarge,
                                    color = Color.White.copy(alpha = 0.85f),
                                    fontWeight = FontWeight.Medium
                                )
                                IconButton(
                                    onClick = { showEditSalaryDialog = true },
                                    modifier = Modifier
                                        .size(34.dp)
                                        .clip(CircleShape)
                                        .background(Color.White.copy(alpha = 0.2f))
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Edit,
                                        contentDescription = "Edit Salary",
                                        tint = Color.White,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.height(4.dp))

                            // Large Hero Balance
                            Text(
                                text = "${String.format("%.1f", remainingBalance)} $currency",
                                style = MaterialTheme.typography.headlineLarge,
                                fontWeight = FontWeight.ExtraBold,
                                color = if (remainingBalance >= 0) Color.White else Color(0xFFFF8A80)
                            )

                            Spacer(modifier = Modifier.height(16.dp))

                            // Secondary Stats Row (Salary vs Expense)
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .background(Color.White.copy(alpha = 0.12f), RoundedCornerShape(14.dp))
                                    .padding(horizontal = 14.dp, vertical = 10.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column {
                                    Text(
                                        text = getString("dashboard_salary_set"),
                                        style = MaterialTheme.typography.labelSmall,
                                        color = Color.White.copy(alpha = 0.75f)
                                    )
                                    Spacer(modifier = Modifier.height(2.dp))
                                    Text(
                                        text = "${String.format("%.1f", monthlySalary)} $currency",
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = Color.White
                                    )
                                }

                                Box(
                                    modifier = Modifier
                                        .width(1.dp)
                                        .height(28.dp)
                                        .background(Color.White.copy(alpha = 0.25f))
                                )

                                Column(horizontalAlignment = Alignment.End) {
                                    Text(
                                        text = getString("dashboard_total_spent"),
                                        style = MaterialTheme.typography.labelSmall,
                                        color = Color.White.copy(alpha = 0.75f)
                                    )
                                    Spacer(modifier = Modifier.height(2.dp))
                                    Text(
                                        text = "${String.format("%.1f", totalExpenseThisMonth)} $currency",
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = Color(0xFFFFCDD2)
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.height(14.dp))

                            // Spent Progress Bar
                            Column {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(
                                        text = getString("dashboard_spent_ratio"),
                                        style = MaterialTheme.typography.labelSmall,
                                        color = Color.White.copy(alpha = 0.85f)
                                    )
                                    Text(
                                        text = "$spentPercentage%",
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = Color.White
                                    )
                                }
                                Spacer(modifier = Modifier.height(6.dp))
                                LinearProgressIndicator(
                                    progress = { (spentPercentage / 100f).coerceIn(0f, 1f) },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(8.dp)
                                        .clip(RoundedCornerShape(4.dp)),
                                    color = if (spentPercentage > 90) Color(0xFFEF4444) else Color(0xFF2DD4BF),
                                    trackColor = Color.White.copy(alpha = 0.3f)
                                )
                            }

                            Spacer(modifier = Modifier.height(12.dp))

                            // Daily Recommended Spending Pill
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = Color.White.copy(alpha = 0.18f),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Icon(
                                            imageVector = Icons.Default.TrendingUp,
                                            contentDescription = null,
                                            tint = Color.White,
                                            modifier = Modifier.size(16.dp)
                                        )
                                        Spacer(modifier = Modifier.width(6.dp))
                                        val dailyPillLabel = try {
                                            String.format(getString("dashboard_daily_limit_pill"), daysRemainingInCycle)
                                        } catch (_: Exception) {
                                            "${getString("dashboard_daily_limit")} ($daysRemainingInCycle):"
                                        }
                                        Text(
                                            text = dailyPillLabel,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = Color.White.copy(alpha = 0.95f)
                                        )
                                    }
                                    Text(
                                        text = "${String.format("%.1f", dailyAllowance)} $currency / ${getString("dashboard_per_day_unit")}",
                                        style = MaterialTheme.typography.labelMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = Color.White
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Debts Overview Banner
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = if (totalMonthlyInstallments > 0) Color(0xFFEF4444).copy(alpha = 0.08f) else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f)
                    ),
                    onClick = onNavigateToDebts
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.weight(1f)
                        ) {
                            Surface(
                                shape = CircleShape,
                                color = if (totalMonthlyInstallments > 0) Color(0xFFEF4444).copy(alpha = 0.15f) else MaterialTheme.colorScheme.primary.copy(alpha = 0.15f),
                                modifier = Modifier.size(38.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        imageVector = Icons.Default.AccountBalance,
                                        contentDescription = null,
                                        tint = if (totalMonthlyInstallments > 0) Color(0xFFEF4444) else MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                            }
                            Spacer(modifier = Modifier.width(12.dp))
                            Column {
                                Text(
                                    text = getString("debts_title"),
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = if (totalMonthlyInstallments > 0)
                                        "${getString("debts_monthly_installment")}: ${String.format("%.1f", totalMonthlyInstallments)} $currency (${getString("debts_impact_notice")})"
                                    else
                                        getString("debts_no_debts"),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }

                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                            contentDescription = "Navigate to Debts",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            // Quick Actions Horizontal Row
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    QuickActionCard(
                        title = getString("dashboard_add_expense_btn"),
                        icon = Icons.Default.Receipt,
                        color = MaterialTheme.colorScheme.primaryContainer,
                        textColor = MaterialTheme.colorScheme.onPrimaryContainer,
                        modifier = Modifier.weight(1f),
                        onClick = { showAddTransactionDialog = true }
                    )
                    QuickActionCard(
                        title = getString("dashboard_scan_sms"),
                        icon = Icons.Default.Sms,
                        color = Color(0xFF10B981).copy(alpha = 0.15f),
                        textColor = Color(0xFF059669),
                        modifier = Modifier.weight(1f),
                        onClick = onScanSms
                    )
                    QuickActionCard(
                        title = getString("dashboard_budgets_btn"),
                        icon = Icons.Default.Category,
                        color = MaterialTheme.colorScheme.secondaryContainer,
                        textColor = MaterialTheme.colorScheme.onSecondaryContainer,
                        modifier = Modifier.weight(1f),
                        onClick = onNavigateToCategories
                    )
                    QuickActionCard(
                        title = getString("tab_goals"),
                        icon = Icons.Default.Savings,
                        color = MaterialTheme.colorScheme.tertiaryContainer,
                        textColor = MaterialTheme.colorScheme.onTertiaryContainer,
                        modifier = Modifier.weight(1f),
                        onClick = onNavigateToGoals
                    )
                }
            }

            // Budget Alerts Section
            if (budgetAlerts.isNotEmpty()) {
                item {
                    BudgetAlertBanner(alerts = budgetAlerts, currencySymbol = currency)
                }
            }

            // Recent Transactions Section
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = getString("dashboard_recent_transactions"),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    TextButton(onClick = onNavigateToTransactions) {
                        Text(text = getString("dashboard_view_all"))
                    }
                }
            }

            if (transactions.isEmpty()) {
                item {
                    EmptyStateGuide(
                        currentLanguage = currentLanguage,
                        onAddClick = { showAddTransactionDialog = true },
                        onScanSmsClick = onScanSms
                    )
                }
            } else {
                val catMap = categories.associateBy { it.id }
                val dateFormat = SimpleDateFormat("dd MMM, hh:mm a", Locale(currentLanguage))

                items(transactions.take(6), key = { it.id }) { tx ->
                    val cat = catMap[tx.categoryId]
                    val catName = cat?.getLocalizedName(currentLanguage) ?: getString("transactions_all_categories")

                    val dismissState = rememberSwipeToDismissBoxState(
                        confirmValueChange = { dismissValue ->
                            when (dismissValue) {
                                SwipeToDismissBoxValue.StartToEnd -> {
                                    onDeleteTransaction(tx)
                                    true
                                }
                                SwipeToDismissBoxValue.EndToStart -> {
                                    transactionToEdit = tx
                                    false
                                }
                                else -> false
                            }
                        }
                    )

                    SwipeToDismissBox(
                        state = dismissState,
                        backgroundContent = {
                            val direction = dismissState.dismissDirection
                            val color = when (direction) {
                                SwipeToDismissBoxValue.StartToEnd -> MaterialTheme.colorScheme.errorContainer
                                SwipeToDismissBoxValue.EndToStart -> MaterialTheme.colorScheme.primaryContainer
                                else -> Color.Transparent
                            }
                            val alignment = when (direction) {
                                SwipeToDismissBoxValue.StartToEnd -> Alignment.CenterStart
                                SwipeToDismissBoxValue.EndToStart -> Alignment.CenterEnd
                                else -> Alignment.Center
                            }
                            val icon = when (direction) {
                                SwipeToDismissBoxValue.StartToEnd -> Icons.Default.Delete
                                SwipeToDismissBoxValue.EndToStart -> Icons.Default.Edit
                                else -> null
                            }
                            val iconTint = when (direction) {
                                SwipeToDismissBoxValue.StartToEnd -> MaterialTheme.colorScheme.onErrorContainer
                                SwipeToDismissBoxValue.EndToStart -> MaterialTheme.colorScheme.onPrimaryContainer
                                else -> MaterialTheme.colorScheme.onSurface
                            }

                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .clip(RoundedCornerShape(16.dp))
                                    .background(color)
                                    .padding(horizontal = 20.dp),
                                contentAlignment = alignment
                            ) {
                                if (icon != null) {
                                    Icon(
                                        imageVector = icon,
                                        contentDescription = null,
                                        tint = iconTint,
                                        modifier = Modifier.size(24.dp)
                                    )
                                }
                            }
                        },
                        content = {
                            Card(
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(16.dp),
                                colors = CardDefaults.cardColors(
                                    containerColor = MaterialTheme.colorScheme.surface
                                ),
                                elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(12.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(42.dp)
                                            .clip(CircleShape)
                                            .background(
                                                if (tx.type == TransactionType.INCOME) Color(0xFF10B981).copy(alpha = 0.2f)
                                                else MaterialTheme.colorScheme.primaryContainer
                                            ),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            imageVector = if (tx.type == TransactionType.INCOME) Icons.Default.AccountBalanceWallet else Icons.Default.Receipt,
                                            contentDescription = null,
                                            tint = if (tx.type == TransactionType.INCOME) Color(0xFF10B981) else MaterialTheme.colorScheme.primary
                                        )
                                    }

                                    Spacer(modifier = Modifier.width(12.dp))

                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = tx.title,
                                            style = MaterialTheme.typography.bodyLarge,
                                            fontWeight = FontWeight.Bold,
                                            color = MaterialTheme.colorScheme.onSurface
                                        )
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            Text(
                                                text = catName,
                                                style = MaterialTheme.typography.labelSmall,
                                                color = MaterialTheme.colorScheme.primary
                                            )
                                            Spacer(modifier = Modifier.width(6.dp))
                                            Text(
                                                text = "• ${dateFormat.format(Date(tx.dateEpochMs))}",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                    }

                                    Column(horizontalAlignment = Alignment.End) {
                                        Text(
                                            text = "${if (tx.type == TransactionType.INCOME) "+" else "-"}${String.format("%.1f", tx.amount)} $currency",
                                            style = MaterialTheme.typography.bodyLarge,
                                            fontWeight = FontWeight.Bold,
                                            color = if (tx.type == TransactionType.INCOME) Color(0xFF10B981) else MaterialTheme.colorScheme.error
                                        )
                                    }
                                }
                            }
                        }
                    )
                }
            }

            item {
                AdBannerComponent(
                    isProUser = isProUser,
                    appliedPromoCode = appliedPromoCode
                )
            }

            item { Spacer(modifier = Modifier.height(24.dp)) }
        }
    }

    if (transactionToEdit != null) {
        EditTransactionDialog(
            transaction = transactionToEdit!!,
            categories = categories,
            currentLanguage = currentLanguage,
            onDismiss = { transactionToEdit = null },
            onConfirm = { updated ->
                onUpdateTransaction(updated)
                transactionToEdit = null
            }
        )
    }

    // Dialog: Edit Salary
    if (showEditSalaryDialog) {
        EditSalaryDialog(
            currentSalary = monthlySalary,
            currentCurrency = currency,
            currentPayday = payday,
            currentLanguage = currentLanguage,
            onDismiss = { showEditSalaryDialog = false },
            onConfirm = { amount, curr, pday ->
                onUpdateSalary(amount, curr, pday)
                showEditSalaryDialog = false
            }
        )
    }

    // Dialog: Add Transaction
    if (showAddTransactionDialog) {
        AddTransactionDialog(
            categories = categories,
            currencySymbol = currency,
            currentLanguage = currentLanguage,
            onDismiss = { showAddTransactionDialog = false },
            onConfirm = { title, amount, catId, type, method, notes ->
                onAddTransaction(title, amount, catId, type, method, notes)
                showAddTransactionDialog = false
            }
        )
    }
}

@Composable
fun QuickActionCard(
    title: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    color: Color,
    textColor: Color,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Card(
        modifier = modifier.clickable { onClick() },
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = color)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 12.dp, horizontal = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Icon(
                imageVector = icon,
                contentDescription = title,
                tint = textColor,
                modifier = Modifier.size(24.dp)
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = title,
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.Bold,
                color = textColor,
                maxLines = 1
            )
        }
    }
}

@Composable
fun EditSalaryDialog(
    currentSalary: Double,
    currentCurrency: String,
    currentPayday: Int = 27,
    currentLanguage: String = "ar",
    onDismiss: () -> Unit,
    onConfirm: (Double, String, Int) -> Unit
) {
    fun getString(key: String): String = LocalizationUtils.getString(key, currentLanguage)

    var salaryText by remember { mutableStateOf(currentSalary.toString()) }
    var currencyText by remember { mutableStateOf(currentCurrency) }
    var payday by remember { mutableIntStateOf(currentPayday) }

    Dialog(onDismissRequest = onDismiss) {
        Surface(
            shape = RoundedCornerShape(20.dp),
            color = MaterialTheme.colorScheme.surface
        ) {
            Column(modifier = Modifier.padding(20.dp)) {
                Text(
                    text = getString("dashboard_edit_salary_title"),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )

                Spacer(modifier = Modifier.height(16.dp))

                OutlinedTextField(
                    value = salaryText,
                    onValueChange = { salaryText = it },
                    label = { Text(getString("dashboard_monthly_salary")) },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp)
                )

                Spacer(modifier = Modifier.height(12.dp))

                Text(
                    text = getString("dashboard_payday_selection_title"),
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold
                )

                Spacer(modifier = Modifier.height(6.dp))

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f), RoundedCornerShape(12.dp))
                        .padding(horizontal = 8.dp, vertical = 4.dp)
                ) {
                    IconButton(
                        onClick = { if (payday > 1) payday-- },
                        modifier = Modifier.size(36.dp)
                    ) {
                        Icon(imageVector = Icons.Default.Remove, contentDescription = "Decrease Day")
                    }

                    val paydayLabel = try {
                        String.format(getString("dashboard_payday_day_label"), payday)
                    } catch (_: Exception) {
                        "Day $payday"
                    }
                    Text(
                        text = paydayLabel,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )

                    IconButton(
                        onClick = { if (payday < 31) payday++ },
                        modifier = Modifier.size(36.dp)
                    ) {
                        Icon(imageVector = Icons.Default.Add, contentDescription = "Increase Day")
                    }
                }

                Spacer(modifier = Modifier.height(4.dp))

                Slider(
                    value = payday.toFloat(),
                    onValueChange = { payday = it.toInt().coerceIn(1, 31) },
                    valueRange = 1f..31f,
                    steps = 29,
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(12.dp))

                OutlinedTextField(
                    value = currencyText,
                    onValueChange = { currencyText = it },
                    label = { Text(getString("settings_currency")) },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp)
                )

                Spacer(modifier = Modifier.height(20.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End
                ) {
                    TextButton(onClick = onDismiss) {
                        Text(getString("dashboard_cancel"))
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Button(
                        onClick = {
                            val amount = salaryText.toDoubleOrNull() ?: currentSalary
                            onConfirm(amount, currencyText.ifBlank { "ر.س" }, payday)
                        }
                    ) {
                        Text(getString("dashboard_save"))
                    }
                }
            }
        }
    }
}
