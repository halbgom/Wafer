package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Category
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.DirectionsCar
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Fastfood
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.LocalHospital
import androidx.compose.material.icons.filled.Movie
import androidx.compose.material.icons.filled.Receipt
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.ShoppingBag
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.example.data.local.entities.CategoryEntity
import com.example.data.local.entities.SalaryEntity
import com.example.data.local.entities.TransactionEntity
import com.example.data.local.entities.TransactionType
import com.example.utils.LocalizationUtils
import com.example.utils.SalaryCycleUtils

val presetCategoryEmojis = listOf(
    "🍔", "🏠", "🚗", "🛒", "⚡", "💊", "🎓", "🎮", 
    "🛍️", "✈️", "☕", "🏋️", "🎁", "🏥", "🍿", "🎨", 
    "🐾", "⚽", "🍕", "🚕", "💡", "💰", "📱", "💇"
)

@Composable
fun CategoriesBudgetScreen(
    categories: List<CategoryEntity>,
    transactions: List<TransactionEntity>,
    currencySymbol: String,
    currentLanguage: String = "ar",
    salarySetting: SalaryEntity? = null,
    onAddCategory: (String, String, String, String, String, Double) -> Unit,
    onUpdateBudgetLimit: (CategoryEntity, Double) -> Unit,
    onDeleteCategory: (CategoryEntity) -> Unit
) {
    fun getString(key: String): String = LocalizationUtils.getString(key, currentLanguage)
    var showAddCategoryDialog by remember { mutableStateOf(false) }
    var selectedCategoryForEdit by remember { mutableStateOf<CategoryEntity?>(null) }

    val currentCycle by remember(salarySetting) {
        derivedStateOf {
            SalaryCycleUtils.getSalaryCycle(payday = salarySetting?.paydayOfMonth ?: 27)
        }
    }

    val expenseTx by remember(transactions, salarySetting) {
        derivedStateOf {
            val cycle = currentCycle
            transactions.filter { tx ->
                tx.type == TransactionType.EXPENSE &&
                (!tx.isSmsAutoImported || tx.isConfirmed) &&
                tx.dateEpochMs >= cycle.startDateMs &&
                tx.dateEpochMs <= cycle.endDateMs
            }
        }
    }
    val categorySpentMap by remember(expenseTx) {
        derivedStateOf {
            expenseTx.groupBy { it.categoryId }
                .mapValues { entry -> entry.value.sumOf { it.amount } }
        }
    }

    val totalAllocatedBudget by remember(categories) {
        derivedStateOf { categories.sumOf { it.budgetLimit } }
    }
    val totalSpentAcrossCategories by remember(expenseTx) {
        derivedStateOf { expenseTx.sumOf { it.amount } }
    }

    Scaffold(
        floatingActionButton = {
            FloatingActionButton(
                onClick = { showAddCategoryDialog = true },
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary
            ) {
                Icon(imageVector = Icons.Default.Add, contentDescription = "إضافة فئة مخصصة")
            }
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item { Spacer(modifier = Modifier.height(8.dp)) }

            // Summary Card
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.primaryContainer
                    )
                ) {
                    Column(modifier = Modifier.padding(18.dp)) {
                        Text(
                            text = getString("categories_total_allocated"),
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = if (totalAllocatedBudget > 0) "${getString("categories_limit")}: ${String.format("%.1f", totalAllocatedBudget)} $currencySymbol" else "${getString("categories_limit")}: ${getString("categories_unrestricted")}",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onPrimaryContainer
                            )
                            Text(
                                text = "${getString("categories_spent")}: ${String.format("%.1f", totalSpentAcrossCategories)} $currencySymbol",
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onPrimaryContainer
                            )
                        }
                    }
                }
            }

            item {
                Text(
                    text = getString("categories_customize_emojis"),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }

            items(categories, key = { it.id }) { cat ->
                val spent = categorySpentMap[cat.id] ?: 0.0
                val limit = cat.budgetLimit
                val isUnlimited = limit <= 0.0
                val percentage = if (!isUnlimited) ((spent / limit) * 100).toInt() else 0
                val isBreached = !isUnlimited && percentage >= 100
                val isWarning = !isUnlimited && percentage >= 80

                val catColor = try {
                    Color(android.graphics.Color.parseColor(cat.colorHex))
                } catch (e: Exception) {
                    MaterialTheme.colorScheme.primary
                }

                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.surface
                    ),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(46.dp)
                                    .clip(CircleShape)
                                    .background(catColor.copy(alpha = 0.2f)),
                                contentAlignment = Alignment.Center
                            ) {
                                if (cat.iconName.isEmojiIcon()) {
                                    Text(
                                        text = cat.iconName,
                                        fontSize = 22.sp
                                    )
                                } else {
                                    val iconVector = when (cat.iconName) {
                                        "home" -> Icons.Default.Home
                                        "shopping_bag" -> Icons.Default.ShoppingBag
                                        "receipt" -> Icons.Default.Receipt
                                        "directions_car" -> Icons.Default.DirectionsCar
                                        "school" -> Icons.Default.School
                                        "restaurant" -> Icons.Default.Fastfood
                                        "local_hospital" -> Icons.Default.LocalHospital
                                        "movie" -> Icons.Default.Movie
                                        else -> Icons.Default.Category
                                    }
                                    Icon(
                                        imageVector = iconVector,
                                        contentDescription = null,
                                        tint = catColor,
                                        modifier = Modifier.size(24.dp)
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.width(12.dp))

                            Column(modifier = Modifier.weight(1f)) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text(
                                        text = cat.getLocalizedName(currentLanguage),
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                    if (cat.isCustom) {
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Surface(
                                            shape = RoundedCornerShape(6.dp),
                                            color = MaterialTheme.colorScheme.secondaryContainer
                                        ) {
                                            Text(
                                                text = getString("categories_custom_badge"),
                                                style = MaterialTheme.typography.labelSmall,
                                                color = MaterialTheme.colorScheme.onSecondaryContainer,
                                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                            )
                                        }
                                    }
                                }
                                Text(
                                    text = if (isUnlimited) "${getString("categories_limit")}: ${getString("categories_unrestricted")}" else "${getString("categories_limit")}: ${String.format("%.1f", limit)} $currencySymbol",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = if (isUnlimited) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }

                            IconButton(onClick = { selectedCategoryForEdit = cat }) {
                                Icon(
                                    imageVector = Icons.Default.Edit,
                                    contentDescription = "تعديل الميزانية",
                                    tint = MaterialTheme.colorScheme.primary
                                )
                            }

                            if (cat.isCustom) {
                                IconButton(onClick = { onDeleteCategory(cat) }) {
                                    Icon(
                                        imageVector = Icons.Default.Delete,
                                        contentDescription = "حذف الفئة",
                                        tint = MaterialTheme.colorScheme.error
                                    )
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(12.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "${getString("categories_spent")}: ${String.format("%.1f", spent)} $currencySymbol",
                                style = MaterialTheme.typography.bodySmall,
                                fontWeight = FontWeight.SemiBold,
                                color = if (isBreached) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurface
                            )
                            if (isUnlimited) {
                                Text(
                                    text = getString("categories_unrestricted"),
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.primary
                                )
                            } else {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    if (isWarning) {
                                        Icon(
                                            imageVector = Icons.Default.Warning,
                                            contentDescription = "تنبيه",
                                            tint = if (isBreached) MaterialTheme.colorScheme.error else Color(0xFFF59E0B),
                                            modifier = Modifier.size(16.dp)
                                        )
                                        Spacer(modifier = Modifier.width(4.dp))
                                    }
                                    Text(
                                        text = "$percentage%",
                                        style = MaterialTheme.typography.labelLarge,
                                        fontWeight = FontWeight.Bold,
                                        color = if (isBreached) MaterialTheme.colorScheme.error else if (isWarning) Color(0xFFF59E0B) else MaterialTheme.colorScheme.primary
                                    )
                                }
                            }
                        }

                        if (!isUnlimited) {
                            Spacer(modifier = Modifier.height(6.dp))
                            LinearProgressIndicator(
                                progress = { (percentage / 100f).coerceIn(0f, 1f) },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(8.dp)
                                    .clip(RoundedCornerShape(4.dp)),
                                color = if (isBreached) MaterialTheme.colorScheme.error else if (isWarning) Color(0xFFF59E0B) else catColor
                            )
                        }
                    }
                }
            }

            item { Spacer(modifier = Modifier.height(24.dp)) }
        }
    }

    // Dialog: Add Custom Category with Emoji Picker
    if (showAddCategoryDialog) {
        AddCategoryDialog(
            currencySymbol = currencySymbol,
            currentLanguage = currentLanguage,
            onDismiss = { showAddCategoryDialog = false },
            onConfirm = { nameAr, emojiIcon, colorHex, limit ->
                onAddCategory(nameAr, nameAr, nameAr, emojiIcon, colorHex, limit)
                showAddCategoryDialog = false
            }
        )
    }

    // Dialog: Edit Category Budget Limit
    selectedCategoryForEdit?.let { cat ->
        EditCategoryBudgetDialog(
            category = cat,
            currencySymbol = currencySymbol,
            currentLanguage = currentLanguage,
            onDismiss = { selectedCategoryForEdit = null },
            onConfirm = { newLimit ->
                onUpdateBudgetLimit(cat, newLimit)
                selectedCategoryForEdit = null
            }
        )
    }
}

fun String.isEmojiIcon(): Boolean {
    if (this.isBlank()) return false
    val firstChar = this.codePointAt(0)
    return firstChar > 0x1F000 || this.length == 1 || this.length == 2
}

@Composable
fun AddCategoryDialog(
    currencySymbol: String,
    currentLanguage: String = "ar",
    onDismiss: () -> Unit,
    onConfirm: (String, String, String, Double) -> Unit
) {
    fun getString(key: String): String = LocalizationUtils.getString(key, currentLanguage)

    var nameAr by remember { mutableStateOf("") }
    var selectedEmoji by remember { mutableStateOf("🛍️") }
    var limitText by remember { mutableStateOf("") }
    var selectedColorHex by remember { mutableStateOf("#10B981") }

    val colorOptions = listOf(
        "#10B981", "#3B82F6", "#8B5CF6", "#F97316",
        "#F59E0B", "#F43F5E", "#14B8A6", "#06B6D4"
    )

    Dialog(onDismissRequest = onDismiss) {
        Surface(
            shape = RoundedCornerShape(20.dp),
            color = MaterialTheme.colorScheme.surface
        ) {
            Column(
                modifier = Modifier
                    .padding(20.dp)
            ) {
                Text(
                    text = getString("categories_add_new"),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )

                Spacer(modifier = Modifier.height(14.dp))

                OutlinedTextField(
                    value = nameAr,
                    onValueChange = { nameAr = it },
                    label = { Text(getString("categories_name")) },
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(8.dp))

                OutlinedTextField(
                    value = limitText,
                    onValueChange = { limitText = it },
                    label = { Text("${getString("categories_budget_limit")} ($currencySymbol) - ${getString("optional_label")}") },
                    placeholder = { Text(getString("categories_unrestricted_placeholder")) },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(12.dp))

                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(presetCategoryEmojis, key = { it }) { emoji ->
                        val isSelected = selectedEmoji == emoji
                        Box(
                            modifier = Modifier
                                .size(42.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(
                                    if (isSelected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceVariant
                                )
                                .border(
                                    width = if (isSelected) 2.dp else 0.dp,
                                    color = if (isSelected) MaterialTheme.colorScheme.primary else Color.Transparent,
                                    shape = RoundedCornerShape(12.dp)
                                )
                                .clickable { selectedEmoji = emoji },
                            contentAlignment = Alignment.Center
                        ) {
                            Text(text = emoji, fontSize = 20.sp)
                        }
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    colorOptions.forEach { hex ->
                        val color = try { Color(android.graphics.Color.parseColor(hex)) } catch (e: Exception) { Color.Gray }
                        val isSelected = selectedColorHex == hex
                        Box(
                            modifier = Modifier
                                .size(32.dp)
                                .clip(CircleShape)
                                .background(color)
                                .border(
                                    width = if (isSelected) 3.dp else 0.dp,
                                    color = if (isSelected) MaterialTheme.colorScheme.onSurface else Color.Transparent,
                                    shape = CircleShape
                                )
                                .clickable { selectedColorHex = hex }
                        )
                    }
                }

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
                            val limit = limitText.toDoubleOrNull() ?: 0.0
                            if (nameAr.isNotBlank()) {
                                onConfirm(nameAr, selectedEmoji, selectedColorHex, limit)
                            }
                        }
                    ) {
                        Text(getString("categories_add_new"))
                    }
                }
            }
        }
    }
}

@Composable
fun EditCategoryBudgetDialog(
    category: CategoryEntity,
    currencySymbol: String,
    currentLanguage: String = "ar",
    onDismiss: () -> Unit,
    onConfirm: (Double) -> Unit
) {
    fun getString(key: String): String = LocalizationUtils.getString(key, currentLanguage)

    var limitText by remember { mutableStateOf(if (category.budgetLimit > 0) category.budgetLimit.toString() else "") }

    Dialog(onDismissRequest = onDismiss) {
        Surface(
            shape = RoundedCornerShape(20.dp),
            color = MaterialTheme.colorScheme.surface
        ) {
            Column(modifier = Modifier.padding(20.dp)) {
                Text(
                    text = "${getString("categories_budget_limit")} (${category.getLocalizedName(currentLanguage)})",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )

                Spacer(modifier = Modifier.height(16.dp))

                OutlinedTextField(
                    value = limitText,
                    onValueChange = { limitText = it },
                    label = { Text("${getString("categories_budget_limit")} ($currencySymbol) - ${getString("optional_label")}") },
                    placeholder = { Text(getString("categories_unrestricted_placeholder")) },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(20.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    TextButton(onClick = {
                        limitText = ""
                        onConfirm(0.0)
                    }) {
                        Text(getString("categories_remove_limit"), color = MaterialTheme.colorScheme.error)
                    }

                    Row {
                        TextButton(onClick = onDismiss) {
                            Text(getString("dashboard_cancel"))
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                        Button(
                            onClick = {
                                val newLimit = limitText.toDoubleOrNull() ?: 0.0
                                onConfirm(newLimit)
                            }
                        ) {
                            Text(getString("dashboard_save"))
                        }
                    }
                }
            }
        }
    }
}
