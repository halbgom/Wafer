package com.example.data.remote

import com.example.data.local.entities.CategoryEntity
import com.example.data.local.entities.DebtEntity
import com.example.data.local.entities.RecurringExpenseEntity
import com.example.data.local.entities.SalaryEntity
import com.example.data.local.entities.SavingsGoalEntity
import com.example.data.local.entities.TransactionEntity
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext

object FirestoreSyncManager {

    private val firestore: FirebaseFirestore?
        get() = try {
            FirebaseFirestore.getInstance()
        } catch (_: Exception) {
            null
        }

    suspend fun uploadTransaction(userId: String, transaction: TransactionEntity) = withContext(Dispatchers.IO) {
        val fs = firestore ?: return@withContext
        try {
            fs.collection("users")
                .document(userId)
                .collection("transactions")
                .document(transaction.id.toString())
                .set(transaction)
                .await()
        } catch (_: Exception) {
            // Silently handle offline/error state
        }
    }

    suspend fun uploadSalary(userId: String, salary: SalaryEntity) = withContext(Dispatchers.IO) {
        val fs = firestore ?: return@withContext
        try {
            fs.collection("users")
                .document(userId)
                .collection("settings")
                .document("salary")
                .set(salary)
                .await()
        } catch (_: Exception) {
            // Silently handle offline/error state
        }
    }

    suspend fun uploadCategory(userId: String, category: CategoryEntity) = withContext(Dispatchers.IO) {
        val fs = firestore ?: return@withContext
        try {
            fs.collection("users")
                .document(userId)
                .collection("categories")
                .document(category.id.toString())
                .set(category)
                .await()
        } catch (_: Exception) {
            // Silently handle offline/error state
        }
    }

    suspend fun uploadSavingsGoal(userId: String, goal: SavingsGoalEntity) = withContext(Dispatchers.IO) {
        val fs = firestore ?: return@withContext
        try {
            fs.collection("users")
                .document(userId)
                .collection("goals")
                .document(goal.id.toString())
                .set(goal)
                .await()
        } catch (_: Exception) {
            // Silently handle offline/error state
        }
    }

    suspend fun uploadDebt(userId: String, debt: DebtEntity) = withContext(Dispatchers.IO) {
        val fs = firestore ?: return@withContext
        try {
            fs.collection("users")
                .document(userId)
                .collection("debts")
                .document(debt.id.toString())
                .set(debt)
                .await()
        } catch (_: Exception) {
            // Silently handle offline/error state
        }
    }

    suspend fun uploadRecurringExpense(userId: String, recurring: RecurringExpenseEntity) = withContext(Dispatchers.IO) {
        val fs = firestore ?: return@withContext
        try {
            fs.collection("users")
                .document(userId)
                .collection("recurring")
                .document(recurring.id.toString())
                .set(recurring)
                .await()
        } catch (_: Exception) {
            // Silently handle offline/error state
        }
    }

    suspend fun syncAllLocalToCloud(
        userId: String,
        salary: SalaryEntity?,
        categories: List<CategoryEntity>,
        transactions: List<TransactionEntity>,
        goals: List<SavingsGoalEntity>,
        debts: List<DebtEntity> = emptyList(),
        recurring: List<RecurringExpenseEntity> = emptyList()
    ) = withContext(Dispatchers.IO) {
        if (salary != null) uploadSalary(userId, salary)
        categories.forEach { uploadCategory(userId, it) }
        transactions.forEach { uploadTransaction(userId, it) }
        goals.forEach { uploadSavingsGoal(userId, it) }
        debts.forEach { uploadDebt(userId, it) }
        recurring.forEach { uploadRecurringExpense(userId, it) }
    }

    suspend fun downloadCloudToLocal(
        userId: String,
        repository: com.example.data.repository.WaferRepository
    ): Boolean = withContext(Dispatchers.IO) {
        val fs = firestore ?: return@withContext false
        var itemCount = 0
        try {
            val userRef = fs.collection("users").document(userId)

            // 1. Download Salary
            val salaryDoc = userRef.collection("settings").document("salary").get().await()
            if (salaryDoc.exists()) {
                val salary = salaryDoc.toObject(SalaryEntity::class.java)
                if (salary != null) {
                    repository.saveSalary(salary)
                    itemCount++
                }
            }

            // 2. Download Categories
            val categoriesDocs = userRef.collection("categories").get().await()
            for (doc in categoriesDocs.documents) {
                val cat = doc.toObject(CategoryEntity::class.java)
                if (cat != null) {
                    repository.addCategory(cat)
                    itemCount++
                }
            }

            // 3. Download Transactions
            val txDocs = userRef.collection("transactions").get().await()
            for (doc in txDocs.documents) {
                val tx = doc.toObject(TransactionEntity::class.java)
                if (tx != null) {
                    repository.addTransaction(tx)
                    itemCount++
                }
            }

            // 4. Download Savings Goals
            val goalDocs = userRef.collection("goals").get().await()
            for (doc in goalDocs.documents) {
                val goal = doc.toObject(SavingsGoalEntity::class.java)
                if (goal != null) {
                    repository.addSavingsGoal(goal)
                    itemCount++
                }
            }

            // 5. Download Debts
            val debtDocs = userRef.collection("debts").get().await()
            for (doc in debtDocs.documents) {
                val debt = doc.toObject(DebtEntity::class.java)
                if (debt != null) {
                    repository.addDebt(debt)
                    itemCount++
                }
            }

            // 6. Download Recurring Expenses
            val recurringDocs = userRef.collection("recurring").get().await()
            for (doc in recurringDocs.documents) {
                val rec = doc.toObject(RecurringExpenseEntity::class.java)
                if (rec != null) {
                    repository.addRecurringExpense(rec)
                    itemCount++
                }
            }

            return@withContext (itemCount > 0)
        } catch (_: Exception) {
            return@withContext false
        }
    }
}
