package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.example.data.local.dao.WaferDao
import com.example.data.local.entities.AppSettingsEntity
import com.example.data.local.entities.CategoryEntity
import com.example.data.local.entities.RecurringExpenseEntity
import com.example.data.local.entities.SalaryEntity
import com.example.data.local.entities.SavingsGoalEntity
import com.example.data.local.entities.TransactionEntity

@Database(
    entities = [
        SalaryEntity::class,
        CategoryEntity::class,
        TransactionEntity::class,
        RecurringExpenseEntity::class,
        SavingsGoalEntity::class,
        AppSettingsEntity::class
    ],
    version = 6,
    exportSchema = false
)
abstract class WaferDatabase : RoomDatabase() {

    abstract fun waferDao(): WaferDao

    companion object {
        @Volatile
        private var INSTANCE: WaferDatabase? = null

        fun getDatabase(context: Context): WaferDatabase {
            return INSTANCE ?: synchronized(this) {
                try {
                    val instance = Room.databaseBuilder(
                        context.applicationContext,
                        WaferDatabase::class.java,
                        "wafer_finance_db"
                    )
                    .fallbackToDestructiveMigration()
                    .build()
                    INSTANCE = instance
                    instance
                } catch (e: Exception) {
                    // حماية التطبيق من الانهيار عند حدوث تعارض في إصدارات قاعدة البيانات
                    context.deleteDatabase("wafer_finance_db")
                    val instance = Room.databaseBuilder(
                        context.applicationContext,
                        WaferDatabase::class.java,
                        "wafer_finance_db"
                    )
                    .fallbackToDestructiveMigration()
                    .build()
                    INSTANCE = instance
                    instance
                }
            }
        }
    }
}
