package com.example.data.local.entities

import androidx.compose.runtime.Immutable
import androidx.room.Entity
import androidx.room.PrimaryKey

@Immutable
@Entity(tableName = "salary_settings")
data class SalaryEntity(
    @PrimaryKey val id: Int = 1,
    val monthlySalary: Double = 10000.0,
    val currencySymbol: String = "ر.س", // SAR default
    val paydayOfMonth: Int = 27,
    val monthYearKey: String = "" // e.g. "2026-08"
)
