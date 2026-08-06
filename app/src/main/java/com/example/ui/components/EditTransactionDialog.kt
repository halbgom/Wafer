package com.example.ui.components

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Category
import androidx.compose.material.icons.filled.Payment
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
import com.example.data.local.entities.TransactionEntity
import com.example.data.local.entities.TransactionType
import com.example.utils.FoodEmojiUtils
import com.example.utils.LocalizationUtils

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EditTransactionDialog(
    transaction: TransactionEntity,
    categories: List<CategoryEntity>,
    currentLanguage: String = "ar",
    onDismiss: () -> Unit,
    onConfirm: (TransactionEntity) -> Unit
) {
    fun getString(key: String): String = LocalizationUtils.getString(key, currentLanguage)

    var title by remember { mutableStateOf(transaction.title) }
    var amountText by remember { mutableStateOf(transaction.amount.toString()) }
    var selectedType by remember { mutableStateOf(transaction.type) }
    var selectedPaymentMethod by remember { mutableStateOf(transaction.paymentMethod) }
    var selectedCategoryId by remember { mutableIntStateOf(transaction.categoryId) }
    var notes by remember { mutableStateOf(transaction.notes) }

    var categoryExpanded by remember { mutableStateOf(false) }
    var paymentExpanded by remember { mutableStateOf(false) }

    Dialog(onDismissRequest = onDismiss) {
        Surface(
            shape = RoundedCornerShape(24.dp),
            color = MaterialTheme.colorScheme.surface,
            tonalElevation = 6.dp
        ) {
            Column(
                modifier = Modifier
                    .padding(24.dp)
                    .fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = getString("dialog_edit_tx_title"),
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )

                // Type selector
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceEvenly
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(end = 8.dp)
                    ) {
                        RadioButton(
                            selected = selectedType == TransactionType.EXPENSE,
                            onClick = { selectedType = TransactionType.EXPENSE }
                        )
                        Text(text = getString("dashboard_tx_expense"))
                    }
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        RadioButton(
                            selected = selectedType == TransactionType.INCOME,
                            onClick = { selectedType = TransactionType.INCOME }
                        )
                        Text(text = getString("dashboard_tx_income"))
                    }
                }

                // Title
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = FoodEmojiUtils.attachEmojiIfMatched(it) },
                    label = { Text(getString("dashboard_tx_name")) },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp)
                )

                // Amount
                OutlinedTextField(
                    value = amountText,
                    onValueChange = { amountText = it },
                    label = { Text(getString("dashboard_tx_amount")) },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp)
                )

                // Category Dropdown
                val selectedCat = categories.find { it.id == selectedCategoryId }
                val catName = selectedCat?.getLocalizedName(currentLanguage) ?: getString("transactions_all_categories")

                ExposedDropdownMenuBox(
                    expanded = categoryExpanded,
                    onExpandedChange = { categoryExpanded = !categoryExpanded }
                ) {
                    OutlinedTextField(
                        value = catName,
                        onValueChange = {},
                        readOnly = true,
                        label = { Text(getString("tab_categories")) },
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = categoryExpanded) },
                        leadingIcon = { Icon(Icons.Default.Category, contentDescription = null) },
                        modifier = Modifier
                            .menuAnchor()
                            .fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp)
                    )
                    ExposedDropdownMenu(
                        expanded = categoryExpanded,
                        onDismissRequest = { categoryExpanded = false }
                    ) {
                        categories.forEach { cat ->
                            DropdownMenuItem(
                                text = { Text(cat.getLocalizedName(currentLanguage)) },
                                onClick = {
                                    selectedCategoryId = cat.id
                                    categoryExpanded = false
                                }
                            )
                        }
                    }
                }

                // Payment Method Dropdown
                val methodText = when (selectedPaymentMethod) {
                    PaymentMethod.SMS_BANK -> getString("payment_sms_bank")
                    PaymentMethod.CREDIT_CARD -> getString("payment_credit_card")
                    PaymentMethod.BANK_TRANSFER -> getString("payment_bank_transfer")
                    PaymentMethod.CASH -> getString("payment_cash")
                }

                ExposedDropdownMenuBox(
                    expanded = paymentExpanded,
                    onExpandedChange = { paymentExpanded = !paymentExpanded }
                ) {
                    OutlinedTextField(
                        value = methodText,
                        onValueChange = {},
                        readOnly = true,
                        label = { Text(getString("dashboard_tx_payment_method")) },
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = paymentExpanded) },
                        leadingIcon = { Icon(Icons.Default.Payment, contentDescription = null) },
                        modifier = Modifier
                            .menuAnchor()
                            .fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp)
                    )
                    ExposedDropdownMenu(
                        expanded = paymentExpanded,
                        onDismissRequest = { paymentExpanded = false }
                    ) {
                        PaymentMethod.entries.forEach { method ->
                            val label = when (method) {
                                PaymentMethod.SMS_BANK -> getString("payment_sms_bank")
                                PaymentMethod.CREDIT_CARD -> getString("payment_credit_card")
                                PaymentMethod.BANK_TRANSFER -> getString("payment_bank_transfer")
                                PaymentMethod.CASH -> getString("payment_cash")
                            }
                            DropdownMenuItem(
                                text = { Text(label) },
                                onClick = {
                                    selectedPaymentMethod = method
                                    paymentExpanded = false
                                }
                            )
                        }
                    }
                }

                // Notes
                OutlinedTextField(
                    value = notes,
                    onValueChange = { notes = it },
                    label = { Text(getString("dashboard_tx_name")) },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp)
                )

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
                            val parsedAmount = amountText.toDoubleOrNull() ?: transaction.amount
                            val updated = transaction.copy(
                                title = title.ifBlank { transaction.title },
                                amount = parsedAmount,
                                categoryId = selectedCategoryId,
                                type = selectedType,
                                paymentMethod = selectedPaymentMethod,
                                notes = notes
                            )
                            onConfirm(updated)
                        },
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text(getString("dialog_edit_tx_save"))
                    }
                }
            }
        }
    }
}
