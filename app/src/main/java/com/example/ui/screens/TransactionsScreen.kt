package com.example.ui.screens

import android.content.Context
import android.content.Intent
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Deselect
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.FilterList
import androidx.compose.material.icons.filled.Receipt
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.SelectAll
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.SwipeToDismissBox
import androidx.compose.material3.SwipeToDismissBoxValue
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberSwipeToDismissBoxState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import com.example.data.local.entities.CategoryEntity
import com.example.data.local.entities.PaymentMethod
import com.example.data.local.entities.SalaryEntity
import com.example.data.local.entities.TransactionEntity
import com.example.data.local.entities.TransactionType
import com.example.ui.components.AdBannerComponent
import com.example.ui.components.EditTransactionDialog
import com.example.ui.viewmodel.TransactionFilter
import com.example.utils.LocalizationUtils
import com.example.utils.SalaryCycleUtils
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun TransactionsScreen(
    transactions: List<TransactionEntity>,
    categories: List<CategoryEntity>,
    salarySetting: SalaryEntity? = null,
    filterState: TransactionFilter,
    currencySymbol: String,
    currentLanguage: String = "ar",
    onQueryChange: (String) -> Unit,
    onCategoryFilterChange: (Int?) -> Unit,
    onPaymentMethodFilterChange: (PaymentMethod?) -> Unit,
    onResetFilters: () -> Unit,
    onDeleteTransaction: (TransactionEntity) -> Unit,
    onDeleteTransactions: (List<TransactionEntity>) -> Unit = {},
    onConfirmSmsTransaction: (TransactionEntity) -> Unit = {},
    onUpdateTransaction: (TransactionEntity) -> Unit = {},
    isProUser: Boolean = false,
    appliedPromoCode: String? = null
) {
    fun getString(key: String): String = LocalizationUtils.getString(key, currentLanguage)
    val context = LocalContext.current

    val currentCycle by remember(salarySetting) {
        derivedStateOf {
            SalaryCycleUtils.getSalaryCycle(payday = salarySetting?.paydayOfMonth ?: 27)
        }
    }

    val currentCycleTransactions by remember(transactions, salarySetting) {
        derivedStateOf {
            val cycle = currentCycle
            transactions.filter { tx ->
                tx.dateEpochMs >= cycle.startDateMs &&
                tx.dateEpochMs <= cycle.endDateMs
            }
        }
    }

    var selectedIds by remember { mutableStateOf(setOf<Long>()) }
    val isMultiSelectMode = selectedIds.isNotEmpty()

    var transactionToEdit by remember { mutableStateOf<TransactionEntity?>(null) }
    val catMap by remember(categories) { derivedStateOf { categories.associateBy { it.id } } }
    val dateFormat = SimpleDateFormat("dd MMMM yyyy, hh:mm a", Locale(currentLanguage))

    val isRtl = LocalLayoutDirection.current == LayoutDirection.Rtl

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp)
    ) {
        Spacer(modifier = Modifier.height(12.dp))

        // Multi-Selection Action Header or Standard Search Input
        if (isMultiSelectMode) {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer
                ),
                elevation = CardDefaults.cardElevation(defaultElevation = 3.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconButton(onClick = { selectedIds = emptySet() }) {
                            Icon(
                                imageVector = Icons.Default.Close,
                                contentDescription = getString("transactions_deselect_all"),
                                tint = MaterialTheme.colorScheme.onPrimaryContainer
                            )
                        }
                        val selectedCntText = try {
                            String.format(getString("transactions_selected_cnt"), selectedIds.size)
                        } catch (_: Exception) {
                            "Selected: ${selectedIds.size}"
                        }
                        Text(
                            text = selectedCntText,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                    }

                    Row(verticalAlignment = Alignment.CenterVertically) {
                        // Select All / Deselect All Button
                        IconButton(
                            onClick = {
                                selectedIds = if (selectedIds.size == currentCycleTransactions.size) {
                                    emptySet()
                                } else {
                                    currentCycleTransactions.map { it.id }.toSet()
                                }
                            }
                        ) {
                            Icon(
                                imageVector = if (selectedIds.size == currentCycleTransactions.size) Icons.Default.Deselect else Icons.Default.SelectAll,
                                contentDescription = getString("transactions_select_all"),
                                tint = MaterialTheme.colorScheme.onPrimaryContainer
                            )
                        }

                        // Share Selected Transactions
                        IconButton(
                            onClick = {
                                val selectedTxs = currentCycleTransactions.filter { it.id in selectedIds }
                                shareTransactions(context, selectedTxs, catMap, currencySymbol, currentLanguage)
                            }
                        ) {
                            Icon(
                                imageVector = Icons.Default.Share,
                                contentDescription = getString("transactions_share_selected"),
                                tint = MaterialTheme.colorScheme.onPrimaryContainer
                            )
                        }

                        // Delete Selected Transactions
                        IconButton(
                            onClick = {
                                val selectedTxs = currentCycleTransactions.filter { it.id in selectedIds }
                                if (selectedTxs.isNotEmpty()) {
                                    onDeleteTransactions(selectedTxs)
                                    selectedIds = emptySet()
                                }
                            }
                        ) {
                            Icon(
                                imageVector = Icons.Default.Delete,
                                contentDescription = getString("transactions_delete_selected"),
                                tint = MaterialTheme.colorScheme.error
                            )
                        }
                    }
                }
            }
        } else {
            // Search Text Field
            OutlinedTextField(
                value = filterState.query,
                onValueChange = onQueryChange,
                modifier = Modifier.fillMaxWidth(),
                placeholder = { Text(getString("transactions_search_placeholder")) },
                leadingIcon = { Icon(imageVector = Icons.Default.Search, contentDescription = "Search") },
                trailingIcon = {
                    if (filterState.query.isNotEmpty()) {
                        IconButton(onClick = { onQueryChange("") }) {
                            Icon(imageVector = Icons.Default.Clear, contentDescription = "Clear")
                        }
                    }
                },
                shape = RoundedCornerShape(16.dp),
                singleLine = true
            )
        }

        Spacer(modifier = Modifier.height(8.dp))

        // Category Filter Chips Row
        LazyRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            item {
                FilterChip(
                    selected = filterState.categoryId == null,
                    onClick = { onCategoryFilterChange(null) },
                    label = { Text(getString("transactions_all_categories")) }
                )
            }
            items(categories, key = { it.id }) { cat ->
                FilterChip(
                    selected = filterState.categoryId == cat.id,
                    onClick = {
                        if (filterState.categoryId == cat.id) onCategoryFilterChange(null)
                        else onCategoryFilterChange(cat.id)
                    },
                    label = { Text(cat.getLocalizedName(currentLanguage)) }
                )
            }
        }

        Spacer(modifier = Modifier.height(4.dp))

        // Payment Method Filter Chips
        LazyRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            item {
                FilterChip(
                    selected = filterState.paymentMethod == null,
                    onClick = { onPaymentMethodFilterChange(null) },
                    label = { Text(getString("transactions_all_methods")) }
                )
            }
            items(PaymentMethod.entries, key = { it.name }) { method ->
                val label = when (method) {
                    PaymentMethod.SMS_BANK -> getString("payment_sms_bank")
                    PaymentMethod.CASH -> getString("payment_cash")
                    PaymentMethod.CREDIT_CARD -> getString("payment_credit_card")
                    PaymentMethod.BANK_TRANSFER -> getString("payment_bank_transfer")
                }
                FilterChip(
                    selected = filterState.paymentMethod == method,
                    onClick = {
                        if (filterState.paymentMethod == method) onPaymentMethodFilterChange(null)
                        else onPaymentMethodFilterChange(method)
                    },
                    label = { Text(label) }
                )
            }
        }

        if (filterState.categoryId != null || filterState.paymentMethod != null || filterState.query.isNotEmpty()) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End
            ) {
                TextButton(onClick = onResetFilters) {
                    Icon(imageVector = Icons.Default.FilterList, contentDescription = null)
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(getString("dashboard_cancel"))
                }
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        // Transactions List
        if (currentCycleTransactions.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(32.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = getString("transactions_no_match"),
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.spacedBy(10.dp),
                contentPadding = PaddingValues(bottom = 80.dp)
            ) {
                items(currentCycleTransactions, key = { it.id }) { tx ->
                    val isSelected = tx.id in selectedIds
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
                                    .clip(RoundedCornerShape(18.dp))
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
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(18.dp))
                                    .combinedClickable(
                                        onClick = {
                                            if (isMultiSelectMode) {
                                                selectedIds = if (isSelected) selectedIds - tx.id else selectedIds + tx.id
                                            }
                                        },
                                        onLongClick = {
                                            selectedIds = if (isSelected) selectedIds - tx.id else selectedIds + tx.id
                                        }
                                    )
                                    .then(
                                        if (isSelected) Modifier.border(
                                            width = 2.dp,
                                            color = MaterialTheme.colorScheme.primary,
                                            shape = RoundedCornerShape(18.dp)
                                        ) else Modifier
                                    ),
                                shape = RoundedCornerShape(18.dp),
                                colors = CardDefaults.cardColors(
                                    containerColor = if (isSelected) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.3f)
                                    else if (!tx.isConfirmed && tx.isSmsAutoImported) MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f)
                                    else MaterialTheme.colorScheme.surface
                                ),
                                elevation = CardDefaults.cardElevation(defaultElevation = if (isSelected) 4.dp else 1.dp)
                            ) {
                                Column(modifier = Modifier.padding(14.dp)) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        if (isMultiSelectMode) {
                                            Checkbox(
                                                checked = isSelected,
                                                onCheckedChange = { checked ->
                                                    selectedIds = if (checked == true) selectedIds + tx.id else selectedIds - tx.id
                                                }
                                            )
                                            Spacer(modifier = Modifier.width(8.dp))
                                        }

                                        // Icon Container
                                        Box(
                                            modifier = Modifier
                                                .size(46.dp)
                                                .clip(CircleShape)
                                                .background(
                                                    if (tx.type == TransactionType.INCOME) Color(0xFF10B981).copy(alpha = 0.18f)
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

                                        // Title & Category Row
                                        Column(modifier = Modifier.weight(1f)) {
                                            Row(verticalAlignment = Alignment.CenterVertically) {
                                                Text(
                                                    text = tx.title,
                                                    style = MaterialTheme.typography.titleMedium,
                                                    fontWeight = FontWeight.Bold,
                                                    color = MaterialTheme.colorScheme.onSurface
                                                )
                                                if (tx.isSmsAutoImported) {
                                                    Spacer(modifier = Modifier.width(6.dp))
                                                    Surface(
                                                        shape = RoundedCornerShape(6.dp),
                                                        color = if (tx.isConfirmed) Color(0xFF10B981).copy(alpha = 0.15f) else Color(0xFFF59E0B).copy(alpha = 0.2f)
                                                    ) {
                                                        Text(
                                                            text = if (tx.isConfirmed) getString("transactions_sms_confirmed") else getString("transactions_sms_unconfirmed"),
                                                            style = MaterialTheme.typography.labelSmall,
                                                            color = if (tx.isConfirmed) Color(0xFF059669) else Color(0xFFD97706),
                                                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                                                            fontWeight = FontWeight.Bold
                                                        )
                                                    }
                                                }
                                            }

                                            Spacer(modifier = Modifier.height(2.dp))

                                            Row(verticalAlignment = Alignment.CenterVertically) {
                                                Text(
                                                    text = catName,
                                                    style = MaterialTheme.typography.bodySmall,
                                                    color = MaterialTheme.colorScheme.primary,
                                                    fontWeight = FontWeight.Medium
                                                )
                                                Spacer(modifier = Modifier.width(8.dp))
                                                val methodLabel = when (tx.paymentMethod) {
                                                    PaymentMethod.SMS_BANK -> getString("payment_sms_bank")
                                                    PaymentMethod.CASH -> getString("payment_cash")
                                                    PaymentMethod.CREDIT_CARD -> getString("payment_credit_card")
                                                    PaymentMethod.BANK_TRANSFER -> getString("payment_bank_transfer")
                                                }
                                                Text(
                                                    text = "• $methodLabel",
                                                    style = MaterialTheme.typography.bodySmall,
                                                    color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.8f)
                                                )
                                            }
                                        }

                                        // Amount Display
                                        Column(horizontalAlignment = Alignment.End) {
                                            Text(
                                                text = "${if (tx.type == TransactionType.INCOME) "+" else "-"}${String.format("%.1f", tx.amount)} $currencySymbol",
                                                style = MaterialTheme.typography.titleMedium,
                                                fontWeight = FontWeight.Bold,
                                                color = if (tx.type == TransactionType.INCOME) Color(0xFF10B981) else MaterialTheme.colorScheme.error
                                            )
                                        }
                                    }

                                    // Unconfirmed SMS Action & Banner Bar
                                    if (tx.isSmsAutoImported && !tx.isConfirmed) {
                                        Spacer(modifier = Modifier.height(10.dp))
                                        Surface(
                                            shape = RoundedCornerShape(10.dp),
                                            color = Color(0xFFFEF3C7),
                                            modifier = Modifier.fillMaxWidth()
                                        ) {
                                            Row(
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .padding(horizontal = 10.dp, vertical = 6.dp),
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.SpaceBetween
                                            ) {
                                                Row(
                                                    verticalAlignment = Alignment.CenterVertically,
                                                    modifier = Modifier.weight(1f)
                                                ) {
                                                    Icon(
                                                        imageVector = Icons.Default.Warning,
                                                        contentDescription = null,
                                                        tint = Color(0xFFD97706),
                                                        modifier = Modifier.size(16.dp)
                                                    )
                                                    Spacer(modifier = Modifier.width(6.dp))
                                                    Text(
                                                        text = getString("transactions_sms_warning_banner"),
                                                        style = MaterialTheme.typography.labelSmall,
                                                        color = Color(0xFF92400E),
                                                        fontWeight = FontWeight.Medium
                                                    )
                                                }

                                                Button(
                                                    onClick = { onConfirmSmsTransaction(tx) },
                                                    colors = ButtonDefaults.buttonColors(
                                                        containerColor = Color(0xFFD97706),
                                                        contentColor = Color.White
                                                    ),
                                                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 2.dp),
                                                    shape = RoundedCornerShape(8.dp),
                                                    modifier = Modifier.height(30.dp)
                                                ) {
                                                    Icon(
                                                        imageVector = Icons.Default.Check,
                                                        contentDescription = null,
                                                        modifier = Modifier.size(14.dp)
                                                    )
                                                    Spacer(modifier = Modifier.width(4.dp))
                                                    Text(
                                                        text = getString("transactions_confirm_btn"),
                                                        style = MaterialTheme.typography.labelSmall,
                                                        fontWeight = FontWeight.Bold
                                                    )
                                                }
                                            }
                                        }
                                    }

                                    if (tx.notes.isNotBlank()) {
                                        Spacer(modifier = Modifier.height(6.dp))
                                        Text(
                                            text = tx.notes,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }

                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(
                                        text = dateFormat.format(Date(tx.dateEpochMs)),
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f)
                                    )
                                }
                            }
                        }
                    )
                }

                item {
                    AdBannerComponent(
                        isProUser = isProUser,
                        appliedPromoCode = appliedPromoCode
                    )
                }
            }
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
}

private fun shareTransactions(
    context: Context,
    txs: List<TransactionEntity>,
    catMap: Map<Int, CategoryEntity>,
    currency: String,
    lang: String
) {
    if (txs.isEmpty()) return
    fun getString(key: String): String = LocalizationUtils.getString(key, lang)
    val dateFormat = SimpleDateFormat("dd/MM/yyyy", Locale(lang))
    val sb = StringBuilder()
    sb.append("${getString("share_report_header")}\n\n")

    txs.forEachIndexed { index, tx ->
        val catName = catMap[tx.categoryId]?.getLocalizedName(lang) ?: getString("transactions_all_categories")
        val typeStr = if (tx.type == TransactionType.INCOME) "+" else "-"
        val dateStr = dateFormat.format(Date(tx.dateEpochMs))
        sb.append("${index + 1}. ${tx.title}\n")
        sb.append("   ${getString("share_amount_label")}: $typeStr${String.format("%.1f", tx.amount)} $currency\n")
        sb.append("   ${getString("share_category_label")}: $catName | ${getString("share_date_label")}: $dateStr\n")
        if (tx.notes.isNotBlank()) {
            sb.append("   ${getString("share_notes_label")}: ${tx.notes}\n")
        }
        sb.append("\n")
    }

    val totalIncome = txs.filter { it.type == TransactionType.INCOME }.sumOf { it.amount }
    val totalExpense = txs.filter { it.type == TransactionType.EXPENSE }.sumOf { it.amount }
    sb.append("${getString("share_total_income")}: ${String.format("%.1f", totalIncome)} $currency\n")
    sb.append("${getString("share_total_expense")}: ${String.format("%.1f", totalExpense)} $currency\n")
    sb.append("${getString("share_net_balance")}: ${String.format("%.1f", totalIncome - totalExpense)} $currency")

    val sendIntent = Intent().apply {
        action = Intent.ACTION_SEND
        putExtra(Intent.EXTRA_TEXT, sb.toString())
        type = "text/plain"
    }
    val shareIntent = Intent.createChooser(sendIntent, getString("transactions_share_selected"))
    context.startActivity(shareIntent)
}
