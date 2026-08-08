package com.example.data.local.entities

import androidx.compose.runtime.Immutable
import androidx.room.Entity
import androidx.room.PrimaryKey

@Immutable
@Entity(tableName = "app_settings")
data class AppSettingsEntity(
    @PrimaryKey val id: Int = 1,
    val language: String = "ar", // "ar", "en", "fr", "es"
    val isDarkMode: Boolean = false,
    val themeMode: String = "SYSTEM", // "SYSTEM", "LIGHT", "DARK"
    val isSystemTheme: Boolean = true,
    val isBiometricEnabled: Boolean = false,
    val pinCode: String = "",
    val isGooglePayLinked: Boolean = true,
    val isCloudSyncEnabled: Boolean = true,
    val lastSyncTimestamp: Long = System.currentTimeMillis(),
    val isOnboardingCompleted: Boolean = false,
    val hasCompletedPreferencesSetup: Boolean = false,
    val userName: String = "مستخدم وَفِّر",
    val userEmail: String = "",
    val accentColorHex: String = "#10B981",
    val currencyCode: String = "JOD",
    val appInstallTimestamp: Long = System.currentTimeMillis(),
    val isProUser: Boolean = false,
    val appliedPromoCode: String = "",
    val isGuestMode: Boolean = false,
    val isDailyNotificationEnabled: Boolean = false,
    val notificationTimeHour: Int = 21,
    val notificationTimeMinute: Int = 0
)
