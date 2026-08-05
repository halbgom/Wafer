package com.example.ui.screens

import androidx.compose.foundation.background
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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.Category
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.PieChart
import androidx.compose.material.icons.filled.ReceiptLong
import androidx.compose.material.icons.filled.Savings
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.PrimaryTabRow
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.local.entities.CategoryEntity
import com.example.data.local.entities.PaymentMethod
import com.example.data.local.entities.SalaryEntity
import com.example.data.local.entities.SavingsGoalEntity
import com.example.data.local.entities.TransactionEntity
import com.example.data.local.entities.TransactionType
import com.example.ui.viewmodel.TransactionFilter
import com.example.ui.components.CategoryExpenseItem
import com.example.ui.components.DonutChart
import com.example.ui.components.IncomeVsExpenseBarChart
import com.example.utils.LocalizationUtils

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AnalyticsScreen(
    salarySetting: SalaryEntity?,
    categories: List<CategoryEntity>,
    transactions: List<TransactionEntity>,
    filteredTransactions: List<TransactionEntity> = transactions,
    goals: List<SavingsGoalEntity> = emptyList(),
    filterState: TransactionFilter = TransactionFilter(),
    currencySymbol: String,
    currentLanguage: String = "ar",
    initialSubTab: Int = 0,
    onQueryChange: (String) -> Unit = {},
    onCategoryFilterChange: (Int?) -> Unit = {},
    onPaymentMethodFilterChange: (PaymentMethod?) -> Unit = {},
    onResetFilters: () -> Unit = {},
    onDeleteTransaction: (TransactionEntity) -> Unit = {},
    onDeleteTransactions: (List<TransactionEntity>) -> Unit = {},
    onConfirmSmsTransaction: (TransactionEntity) -> Unit = {},
    onUpdateTransaction: (TransactionEntity) -> Unit = {},
    onAddCategory: (String, String, String, String, String, Double) -> Unit = { _, _, _, _, _, _ -> },
    onUpdateBudgetLimit: (CategoryEntity, Double) -> Unit = { _, _ -> },
    onDeleteCategory: (CategoryEntity) -> Unit = {},
    onAddGoal: (String, Double, Double, Int, String, String) -> Unit = { _, _, _, _, _, _ -> },
    onDepositToGoal: (SavingsGoalEntity, Double) -> Unit = { _, _ -> },
    onDeleteGoal: (SavingsGoalEntity) -> Unit = {}
) {
    fun getString(key: String): String = LocalizationUtils.getString(key, currentLanguage)

    var activeSubTab by remember(initialSubTab) { mutableIntStateOf(initialSubTab) }

    val subTabTitles = listOf(
        getString("analytics_title"),
        getString("tab_categories"),
        getString("tab_goals"),
        getString("tab_transactions")
    )

    Column(modifier = Modifier.fillMaxSize()) {
        // Unified Sub-Tab Row
        PrimaryTabRow(
            selectedTabIndex = activeSubTab,
            containerColor = MaterialTheme.colorScheme.surface,
            contentColor = MaterialTheme.colorScheme.primary,
            modifier = Modifier.fillMaxWidth()
        ) {
            subTabTitles.forEachIndexed { index, title ->
                Tab(
                    selected = activeSubTab == index,
                    onClick = { activeSubTab = index },
                    text = {
                        Text(
                            text = title,
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = if (activeSubTab == index) FontWeight.Bold else FontWeight.Normal
                        )
                    },
                    icon = {
                        val iconVec = when (index) {
                            0 -> Icons.Default.BarChart
                            1 -> Icons.Default.Category
                            2 -> Icons.Default.Savings
                            else -> Icons.Default.ReceiptLong
                        }
                        Icon(imageVector = iconVec, contentDescription = title, modifier = Modifier.size(18.dp))
                    }
                )
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        val infoBannerText = when (activeSubTab) {
            0 -> "📊 التقارير المالية والتحليلات: توضح توزيع مصاريفك بحسب الفئات والمقارنة بين إجمالي الدخل والمصاريف لمساعدتك في فهم نمط استهلاكك."
            1 -> "🏷️ الميزانيات: تتيح لك تحديد سقف مالي اختياري لكل فئة مصروف لمراقبة حدود إنفاقك الشهرية والتحكم بها."
            2 -> "🎯 الأهداف المالية: تساعدك على ادخار مبالغ محددة لشراء منتجات، حث مالي للطوارئ، أو التخطيط لمشاريع مستقبلية."
            else -> "📝 سجل المعاملات: يعرض كافة مصاريفك ودخلك بالتفصيل مع إمكانية البحث والفلترة والسحب للتعديل أو الحذف."
        }

        TabInfoBannerCard(infoText = infoBannerText)

        Spacer(modifier = Modifier.height(4.dp))

        when (activeSubTab) {
            0 -> AnalyticsChartsContent(
                salarySetting = salarySetting,
                categories = categories,
                transactions = transactions,
                currencySymbol = currencySymbol,
                currentLanguage = currentLanguage
            )

            1 -> CategoriesBudgetScreen(
                categories = categories,
                transactions = transactions,
                currencySymbol = currencySymbol,
                currentLanguage = currentLanguage,
                onAddCategory = onAddCategory,
                onUpdateBudgetLimit = onUpdateBudgetLimit,
                onDeleteCategory = onDeleteCategory
            )

            2 -> SavingsGoalsScreen(
                goals = goals,
                currencySymbol = currencySymbol,
                currentLanguage = currentLanguage,
                onAddGoal = onAddGoal,
                onDepositToGoal = onDepositToGoal,
                onDeleteGoal = onDeleteGoal
            )

            3 -> TransactionsScreen(
                transactions = filteredTransactions,
                categories = categories,
                filterState = filterState,
                currencySymbol = currencySymbol,
                currentLanguage = currentLanguage,
                onQueryChange = onQueryChange,
                onCategoryFilterChange = onCategoryFilterChange,
                onPaymentMethodFilterChange = onPaymentMethodFilterChange,
                onResetFilters = onResetFilters,
                onDeleteTransaction = onDeleteTransaction,
                onDeleteTransactions = onDeleteTransactions,
                onConfirmSmsTransaction = onConfirmSmsTransaction,
                onUpdateTransaction = onUpdateTransaction
            )
        }
    }
}

@Composable
private fun AnalyticsChartsContent(
    salarySetting: SalaryEntity?,
    categories: List<CategoryEntity>,
    transactions: List<TransactionEntity>,
    currencySymbol: String,
    currentLanguage: String = "ar"
) {
    fun getString(key: String): String = LocalizationUtils.getString(key, currentLanguage)

    val monthlySalary = salarySetting?.monthlySalary ?: 10000.0

    val confirmedTx = transactions.filter { !it.isSmsAutoImported || it.isConfirmed }
    val expenseTx = confirmedTx.filter { it.type == TransactionType.EXPENSE }
    val incomeTx = confirmedTx.filter { it.type == TransactionType.INCOME }

    val totalExpense = expenseTx.sumOf { it.amount }
    val totalIncome = monthlySalary + incomeTx.sumOf { it.amount }

    val catMap = categories.associateBy { it.id }
    val categorySpentTotals = expenseTx.groupBy { it.categoryId }
        .mapValues { entry -> entry.value.sumOf { it.amount } }

    val chartItems = categorySpentTotals.mapNotNull { (catId, spent) ->
        val cat = catMap[catId] ?: return@mapNotNull null
        val pct = if (totalExpense > 0) ((spent / totalExpense) * 100).toFloat() else 0f
        CategoryExpenseItem(category = cat, amount = spent, percentage = pct)
    }.sortedByDescending { it.amount }

    val topCategoryItem = chartItems.firstOrNull()

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item { Spacer(modifier = Modifier.height(4.dp)) }

        // Smart Insight Card
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.8f)
                )
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.primary),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.AutoAwesome,
                            contentDescription = "AI Insight",
                            tint = Color.White
                        )
                    }

                    Spacer(modifier = Modifier.width(12.dp))

                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = getString("analytics_smart_tips"),
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        val text = if (topCategoryItem != null) {
                            val catName = topCategoryItem.category.getLocalizedName(currentLanguage)
                            when (currentLanguage) {
                                "en" -> "Top spending category is ($catName) at ${topCategoryItem.percentage.toInt()}% of total monthly expenses."
                                "fr" -> "La catégorie la plus dépensière est ($catName) avec ${topCategoryItem.percentage.toInt()}% des dépenses."
                                "es" -> "La categoría de mayor gasto es ($catName) con un ${topCategoryItem.percentage.toInt()}% de los gastos."
                                else -> "أعلى فئة إنفاق هي ($catName) بنسبة ${topCategoryItem.percentage.toInt()}% من إجمالي مصروفاتك الشهرية."
                            }
                        } else {
                            when (currentLanguage) {
                                "en" -> "Log transactions to view automated spending analytics."
                                "fr" -> "Enregistrez vos dépenses pour voir l'analyse automatique."
                                "es" -> "Registre sus gastos para ver el análisis automático."
                                else -> "قم بتسجيل مصروفاتك لمشاهدة التحليل التلقائي لتوزيع ميزانيتك."
                            }
                        }
                        Text(
                            text = text,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.9f)
                        )
                    }
                }
            }
        }

        // Donut Chart Card
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surface
                ),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.PieChart,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = getString("analytics_expense_by_category"),
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    DonutChart(
                        items = chartItems,
                        totalExpense = totalExpense,
                        currencySymbol = currencySymbol,
                        currentLanguage = currentLanguage
                    )
                }
            }
        }

        // Income vs Expense Comparison Bar Chart Card
        item {
            IncomeVsExpenseBarChart(
                income = totalIncome,
                expense = totalExpense,
                currencySymbol = currencySymbol,
                currentLanguage = currentLanguage
            )
        }

        // Detailed Category Spending Breakdown List
        item {
            Text(
                text = getString("analytics_expense_by_category"),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
        }

        items(chartItems, key = { it.category.id }) { item ->
            val catColor = try {
                Color(android.graphics.Color.parseColor(item.category.colorHex))
            } catch (e: Exception) {
                MaterialTheme.colorScheme.primary
            }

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
                        .padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(12.dp)
                            .clip(CircleShape)
                            .background(catColor)
                    )

                    Spacer(modifier = Modifier.width(12.dp))

                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = item.category.getLocalizedName(currentLanguage),
                            style = MaterialTheme.typography.bodyLarge,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "${item.percentage.toInt()}%",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }

                    Text(
                        text = "${String.format("%.1f", item.amount)} $currencySymbol",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            }
        }

        item { Spacer(modifier = Modifier.height(24.dp)) }
    }
}

@Composable
fun TabInfoBannerCard(
    infoText: String,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 4.dp),
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.35f)
        )
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = Icons.Default.Info,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(20.dp)
            )
            Spacer(modifier = Modifier.width(10.dp))
            Text(
                text = infoText,
                style = MaterialTheme.typography.bodySmall,
                fontWeight = FontWeight.Medium,
                color = MaterialTheme.colorScheme.onSurface,
                lineHeight = 18.sp
            )
        }
    }
}
