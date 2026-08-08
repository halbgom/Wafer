package com.example.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import com.example.data.local.entities.CategoryEntity
import com.example.data.local.entities.PaymentMethod
import com.example.data.local.entities.TransactionType
import com.example.utils.FoodEmojiUtils
import com.example.utils.LocalizationUtils

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddTransactionDialog(
    categories: List<CategoryEntity>,
    currencySymbol: String,
    currentLanguage: String = "ar",
    onDismiss: () -> Unit,
    onConfirm: (String, Double, Int, TransactionType, PaymentMethod, String) -> Unit
) {
    fun getString(key: String): String = LocalizationUtils.getString(key, currentLanguage)

    var title by remember { mutableStateOf("") }
    var amountText by remember { mutableStateOf("") }
    var selectedType by remember { mutableStateOf(TransactionType.EXPENSE) }
    var selectedMethod by remember { mutableStateOf(PaymentMethod.SMS_BANK) }
    var selectedCatId by remember { mutableIntStateOf(categories.firstOrNull()?.id ?: 1) }
    var notes by remember { mutableStateOf("") }

    var expandedCatMenu by remember { mutableStateOf(false) }

    Dialog(onDismissRequest = onDismiss) {
        Surface(
            shape = RoundedCornerShape(20.dp),
            color = MaterialTheme.colorScheme.surface
        ) {
            Column(modifier = Modifier.padding(20.dp)) {
                Text(
                    text = getString("dashboard_add_tx_title"),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )

                Spacer(modifier = Modifier.height(16.dp))

                // Type Toggle (Expense vs Income)
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        RadioButton(
                            selected = selectedType == TransactionType.EXPENSE,
                            onClick = { selectedType = TransactionType.EXPENSE }
                        )
                        Text(getString("dashboard_tx_expense"))
                    }
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        RadioButton(
                            selected = selectedType == TransactionType.INCOME,
                            onClick = { selectedType = TransactionType.INCOME }
                        )
                        Text(getString("dashboard_tx_income"))
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                // Title Input Field with Food Emoji Auto-Detection & Auto-Category Selection
                OutlinedTextField(
                    value = title,
                    onValueChange = { input ->
                        val emojiAttached = FoodEmojiUtils.attachEmojiIfMatched(input)
                        title = emojiAttached
                        
                        // Auto-detect Category based on input text
                        val autoCatId = autoDetectCategory(emojiAttached, categories)
                        if (autoCatId != null) {
                            selectedCatId = autoCatId
                        }
                    },
                    label = { Text(getString("dashboard_tx_name")) },
                    placeholder = { Text(getString("tx_placeholder")) },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp)
                )

                Spacer(modifier = Modifier.height(8.dp))

                OutlinedTextField(
                    value = amountText,
                    onValueChange = { amountText = it },
                    label = { Text("${getString("dashboard_tx_amount")} ($currencySymbol)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp)
                )

                Spacer(modifier = Modifier.height(8.dp))

                // Category Dropdown
                val selectedCat = categories.find { it.id == selectedCatId }
                ExposedDropdownMenuBox(
                    expanded = expandedCatMenu,
                    onExpandedChange = { expandedCatMenu = !expandedCatMenu }
                ) {
                    OutlinedTextField(
                        value = selectedCat?.getLocalizedName(currentLanguage) ?: getString("transactions_all_categories"),
                        onValueChange = {},
                        readOnly = true,
                        label = { Text(getString("tab_categories")) },
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expandedCatMenu) },
                        modifier = Modifier
                            .menuAnchor()
                            .fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp)
                    )
                    ExposedDropdownMenu(
                        expanded = expandedCatMenu,
                        onDismissRequest = { expandedCatMenu = false }
                    ) {
                        categories.forEach { cat ->
                            DropdownMenuItem(
                                text = { Text(cat.getLocalizedName(currentLanguage)) },
                                onClick = {
                                    selectedCatId = cat.id
                                    expandedCatMenu = false
                                }
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))

                // Payment Method Selector
                Text(text = "${getString("dashboard_tx_payment_method")}:", style = MaterialTheme.typography.bodySmall)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    PaymentMethod.values().forEach { method ->
                        val isSelected = selectedMethod == method
                        val label = when (method) {
                            PaymentMethod.SMS_BANK -> getString("payment_sms_bank")
                            PaymentMethod.CASH -> getString("dashboard_tx_cash")
                            PaymentMethod.CREDIT_CARD -> getString("dashboard_tx_card")
                            PaymentMethod.BANK_TRANSFER -> getString("dashboard_tx_transfer")
                        }
                        Surface(
                            onClick = { selectedMethod = method },
                            shape = RoundedCornerShape(12.dp),
                            color = if (isSelected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceVariant,
                            modifier = Modifier.weight(1f)
                        ) {
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier.padding(horizontal = 4.dp, vertical = 8.dp)
                            ) {
                                Text(
                                    text = label,
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                                    maxLines = 1
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))

                OutlinedTextField(
                    value = notes,
                    onValueChange = { notes = it },
                    label = { Text(getString("notes_optional")) },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp)
                )

                Spacer(modifier = Modifier.height(16.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End
                ) {
                    TextButton(onClick = onDismiss) {
                        Text(getString("dialog_cancel"))
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Button(
                        onClick = {
                            val amount = amountText.toDoubleOrNull() ?: 0.0
                            val finalTitle = FoodEmojiUtils.attachEmojiIfMatched(title.ifBlank { getString("tx_untitled") })
                            onConfirm(finalTitle, amount, selectedCatId, selectedType, selectedMethod, notes)
                        }
                    ) {
                        Text(getString("dialog_add"))
                    }
                }
            }
        }
    }
}

/**
 * تلقائي التحديد للفئة بناءً على الكلمات المفتاحية في عنوان المعاملة
 */
private fun autoDetectCategory(title: String, categories: List<CategoryEntity>): Int? {
    val cleanTitle = title.lowercase()
    if (cleanTitle.isBlank()) return null

    for (cat in categories) {
        val nameAr = cat.nameAr.lowercase()
        val nameEn = cat.nameEn.lowercase()

        // Food / Restaurants / Groceries
        if ((nameAr.contains("طعام") || nameAr.contains("مطاعم") || nameAr.contains("أكل") || nameEn.contains("food") || nameEn.contains("dining")) &&
            listOf("حليب", "خبز", "لحم", "دجاج", "أرز", "ارز", "قهوة", "شاي", "ماء", "بيض", "جبن", "مطعم", "بيتزا", "برجر", "شاورما", "عصير", "اكل", "وجبة", "سوبرماركت", "بقال").any { cleanTitle.contains(it) }) {
            return cat.id
        }
        // Transport / Fuel
        if ((nameAr.contains("مواصلات") || nameAr.contains("وقود") || nameAr.contains("سيارة") || nameEn.contains("transport") || nameEn.contains("fuel")) &&
            listOf("بنزين", "وقود", "تاكسي", "أوبر", "سيارة", "صيانة", "مغسلة", "حافلة", "قطار", "طيران").any { cleanTitle.contains(it) }) {
            return cat.id
        }
        // Bills / Housing / Utilities
        if ((nameAr.contains("فواتير") || nameAr.contains("خدمات") || nameAr.contains("سكن") || nameEn.contains("bills") || nameEn.contains("utilities")) &&
            listOf("كهرباء", "ماء", "نت", "إنترنت", "انترنت", "فاتورة", "إيجار", "ايجار", "هاتف", "شحن").any { cleanTitle.contains(it) }) {
            return cat.id
        }
        // Health / Pharmacy
        if ((nameAr.contains("صحة") || nameAr.contains("علاج") || nameAr.contains("صيدلية") || nameEn.contains("health") || nameEn.contains("medical")) &&
            listOf("دواء", "علاج", "صيدلية", "مستشفى", "طبيب", "عيادة", "فحص").any { cleanTitle.contains(it) }) {
            return cat.id
        }
        // Shopping
        if ((nameAr.contains("تسوق") || nameAr.contains("مشتريات") || nameAr.contains("ملابس") || nameEn.contains("shopping")) &&
            listOf("ملابس", "قميص", "حذاء", "ساعة", "عطر", "حقيبة", "محل", "متجر").any { cleanTitle.contains(it) }) {
            return cat.id
        }
    }
    return null
}
