package com.example.data.local.entities

import androidx.compose.runtime.Immutable
import androidx.room.Entity
import androidx.room.PrimaryKey

enum class TransactionType {
    EXPENSE, INCOME
}

enum class PaymentMethod {
    SMS_BANK, CASH, CREDIT_CARD, BANK_TRANSFER
}

@Immutable
@Entity(tableName = "transactions")
data class TransactionEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val amount: Double,
    val categoryId: Int,
    val dateEpochMs: Long,
    val type: TransactionType = TransactionType.EXPENSE,
    val paymentMethod: PaymentMethod = PaymentMethod.CASH,
    val notes: String = "",
    val isRecurring: Boolean = false,
    val isGooglePayImported: Boolean = false,
    val isSmsAutoImported: Boolean = false,
    val isConfirmed: Boolean = true
)
