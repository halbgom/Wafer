package com.example.data.local.entities

import androidx.compose.runtime.Immutable
import androidx.room.Entity
import androidx.room.PrimaryKey

@Immutable
@Entity(tableName = "categories")
data class CategoryEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val nameAr: String,
    val nameEn: String,
    val nameFr: String,
    val iconName: String,
    val colorHex: String,
    val budgetLimit: Double,
    val isCustom: Boolean = false
) {
    fun getLocalizedName(lang: String): String {
        return when (lang) {
            "en" -> nameEn.ifBlank { nameAr }
            "fr" -> nameFr.ifBlank { nameEn.ifBlank { nameAr } }
            "es" -> nameEn.ifBlank { nameAr }
            else -> nameAr
        }
    }
}
