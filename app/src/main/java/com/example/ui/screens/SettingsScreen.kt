package com.example.ui.screens

import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.ColumnScope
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
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.BrightnessAuto
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Cloud
import androidx.compose.material.icons.filled.CloudDownload
import androidx.compose.material.icons.filled.CloudUpload
import androidx.compose.material.icons.filled.ColorLens
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Fingerprint
import androidx.compose.material.icons.filled.FolderOpen
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.LightMode
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Payment
import androidx.compose.material.icons.filled.PictureAsPdf
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.TableChart
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Divider
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.fragment.app.FragmentActivity
import com.example.data.local.entities.SalaryEntity
import com.example.utils.BiometricAuthManager
import com.example.utils.LocalizationUtils
import com.example.utils.SalaryCycleUtils

data class ThemeColorOption(
    val key: String,
    val hex: String
)

val themeColorOptions = listOf(
    ThemeColorOption("theme_emerald", "#10B981"),
    ThemeColorOption("theme_blue", "#3B82F6"),
    ThemeColorOption("theme_purple", "#8B5CF6"),
    ThemeColorOption("theme_orange", "#F97316"),
    ThemeColorOption("theme_gold", "#F59E0B"),
    ThemeColorOption("theme_pink", "#F43F5E"),
    ThemeColorOption("theme_turquoise", "#14B8A6"),
    ThemeColorOption("theme_cyan", "#06B6D4")
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(
    userEmail: String?,
    isBiometricEnabled: Boolean,
    currentLanguage: String,
    currentThemeColorHex: String,
    currentThemeMode: String = "SYSTEM",
    currentCurrencyCode: String = "JOD",
    salarySetting: SalaryEntity? = null,
    isProUser: Boolean = false,
    appliedPromoCode: String = "",
    isGuestMode: Boolean = false,
    isDailyNotificationEnabled: Boolean = false,
    notificationTimeHour: Int = 21,
    notificationTimeMinute: Int = 0,
    onToggleBiometric: (Boolean) -> Unit,
    onChangeLanguage: (String) -> Unit,
    onChangeThemeColor: (String) -> Unit,
    onChangeThemeMode: (String) -> Unit = {},
    onChangeCurrency: (String) -> Unit = {},
    onUpdateSalary: (Double, String, Int) -> Unit = { _, _, _ -> },
    onGoogleSignInClick: () -> Unit,
    onScanSms: () -> Unit,
    onExportBackupJson: () -> String,
    onImportBackupJson: (String) -> Unit,
    onExportBackupFile: () -> Unit = {},
    onRestoreBackupUri: (android.net.Uri) -> Unit = {},
    onClearData: () -> Unit = {},
    onDeleteLocalBackups: () -> Unit = {},
    onExportPdfReport: () -> Unit,
    onExportExcelReport: () -> Unit,
    onApplyPromoCode: (String) -> Pair<Boolean, String> = { Pair(false, "") },
    onOpenPaywall: () -> Unit = {},
    onToggleDailyNotification: (Boolean) -> Unit = {},
    onUpdateNotificationTime: (Int, Int) -> Unit = { _, _ -> },
    onSyncCloudData: () -> Unit = {},
    isExporting: Boolean = false
) {
    val context = LocalContext.current
    val activity = context as? FragmentActivity
    val biometricAuthManager = remember(context) { BiometricAuthManager(context) }

    // State for Collapsible / Accordion Cards (Card 0 expanded by default)
    var expandedCardIndex by remember { mutableStateOf<Int?>(0) }

    var showImportDialog by remember { mutableStateOf(false) }
    var showClearConfirmDialog by remember { mutableStateOf(false) }
    var showTimePicker by remember { mutableStateOf(false) }
    var importJsonText by remember { mutableStateOf("") }
    var expandedLangMenu by remember { mutableStateOf(false) }
    var expandedCurrencyMenu by remember { mutableStateOf(false) }
    var settingsPromoCodeInput by remember { mutableStateOf("") }

    // SAF File Picker for JSON Backup Restoration
    val jsonPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri ->
        uri?.let { onRestoreBackupUri(it) }
    }

    var salaryInput by remember(salarySetting) {
        mutableStateOf(salarySetting?.monthlySalary?.toString() ?: "1000")
    }
    var selectedPayday by remember(salarySetting) {
        mutableIntStateOf(salarySetting?.paydayOfMonth ?: 1)
    }

    fun getString(key: String): String = LocalizationUtils.getString(key, currentLanguage)

    val formattedTime = remember(notificationTimeHour, notificationTimeMinute) {
        val amPm = if (notificationTimeHour >= 12) "PM" else "AM"
        val h = if (notificationTimeHour % 12 == 0) 12 else notificationTimeHour % 12
        val m = String.format("%02d", notificationTimeMinute)
        "$h:$m $amPm"
    }

    if (showTimePicker) {
        val timePickerDialog = android.app.TimePickerDialog(
            context,
            { _, selectedHour, selectedMinute ->
                onUpdateNotificationTime(selectedHour, selectedMinute)
                showTimePicker = false
            },
            notificationTimeHour,
            notificationTimeMinute,
            false
        )
        timePickerDialog.setOnDismissListener { showTimePicker = false }
        timePickerDialog.show()
    }

    if (isExporting) {
        androidx.compose.ui.window.Dialog(onDismissRequest = {}) {
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = MaterialTheme.colorScheme.surface,
                tonalElevation = 6.dp
            ) {
                Row(
                    modifier = Modifier.padding(24.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    androidx.compose.material3.CircularProgressIndicator(
                        color = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        text = getString("settings_exporting_report"),
                        style = MaterialTheme.typography.bodyLarge,
                        fontWeight = FontWeight.Medium
                    )
                }
            }
        }
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item { Spacer(modifier = Modifier.height(8.dp)) }

        item {
            Text(
                text = getString("settings_title"),
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface
            )
        }

        // =========================================================================
        // CARD 1: 1. الحساب والنسخ الاحتياطي (Account & Backup)
        // =========================================================================
        item {
            AccordionCard(
                title = getString("settings_card_1"),
                icon = Icons.Default.AccountCircle,
                isExpanded = expandedCardIndex == 0,
                onHeaderClick = {
                    expandedCardIndex = if (expandedCardIndex == 0) null else 0
                }
            ) {
                // 1. Account Status Sub-Card
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f)
                    )
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(44.dp)
                                    .clip(CircleShape)
                                    .background(
                                        if (isGuestMode || userEmail.isNullOrBlank())
                                            MaterialTheme.colorScheme.secondary.copy(alpha = 0.2f)
                                        else Color(0xFF1A73E8).copy(alpha = 0.2f)
                                    ),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.AccountCircle,
                                    contentDescription = null,
                                    tint = if (isGuestMode || userEmail.isNullOrBlank())
                                        MaterialTheme.colorScheme.secondary
                                    else Color(0xFF1A73E8),
                                    modifier = Modifier.size(26.dp)
                                )
                            }

                            Spacer(modifier = Modifier.width(12.dp))

                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = if (isGuestMode || userEmail.isNullOrBlank())
                                        getString("guest_badge")
                                    else
                                        getString("settings_account"),
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = userEmail ?: "Guest Mode",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }

                            Button(
                                onClick = onGoogleSignInClick,
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                Text(
                                    if (!userEmail.isNullOrBlank())
                                        getString("settings_btn_google_signout")
                                    else
                                        getString("guest_exit_signin_btn")
                                )
                            }
                        }

                        if (isGuestMode || userEmail.isNullOrBlank()) {
                            Spacer(modifier = Modifier.height(10.dp))
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = MaterialTheme.colorScheme.surface,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(
                                    text = getString("guest_cloud_sync_prompt"),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.padding(10.dp)
                                )
                            }
                        }
                    }
                }

                // 2. Cloud Sync Sub-Card
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f)
                    )
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Default.Cloud,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(26.dp)
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = getString("cloud_sync_title"),
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = if (isGuestMode || userEmail.isNullOrBlank())
                                    getString("cloud_sync_guest_subtitle")
                                else
                                    getString("cloud_sync_auto_subtitle"),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Spacer(modifier = Modifier.width(6.dp))
                        Button(
                            onClick = {
                                if (isGuestMode || userEmail.isNullOrBlank()) {
                                    Toast.makeText(context, getString("guest_cloud_sync_prompt"), Toast.LENGTH_LONG).show()
                                } else {
                                    onSyncCloudData()
                                }
                            },
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Text(getString("sync_now_btn"), maxLines = 1)
                        }
                    }
                }

                // 3. Encrypted Backup & Restore Sub-Card
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f)
                    )
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.Security,
                                contentDescription = null,
                                tint = Color(0xFF10B981)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Column {
                                Text(
                                    text = getString("settings_backup_title"),
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = getString("settings_backup_subtitle"),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(12.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Button(
                                onClick = { onExportBackupFile() },
                                modifier = Modifier.weight(1f),
                                shape = RoundedCornerShape(12.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = Color(0xFF10B981)
                                )
                            ) {
                                Icon(imageVector = Icons.Default.CloudUpload, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(getString("settings_export_json_file"), fontSize = 12.sp)
                            }

                            OutlinedButton(
                                onClick = { jsonPickerLauncher.launch("application/json") },
                                modifier = Modifier.weight(1f),
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                Icon(imageVector = Icons.Default.FolderOpen, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(getString("settings_restore_file"), fontSize = 12.sp)
                            }
                        }

                        Spacer(modifier = Modifier.height(8.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            OutlinedButton(
                                onClick = { showImportDialog = true },
                                modifier = Modifier.weight(1f),
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                Icon(imageVector = Icons.Default.CloudDownload, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(getString("settings_paste_json"), fontSize = 12.sp)
                            }

                            OutlinedButton(
                                onClick = { showClearConfirmDialog = true },
                                modifier = Modifier.weight(1f),
                                shape = RoundedCornerShape(12.dp),
                                colors = ButtonDefaults.outlinedButtonColors(
                                    contentColor = MaterialTheme.colorScheme.error
                                )
                            ) {
                                Icon(imageVector = Icons.Default.Delete, contentDescription = null, tint = MaterialTheme.colorScheme.error, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(getString("settings_delete_reset"), fontSize = 12.sp)
                            }
                        }
                    }
                }

                // 4. Export Reports Sub-Card (PDF / Excel)
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f)
                    )
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Text(
                            text = getString("settings_export_reports"),
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold
                        )

                        Spacer(modifier = Modifier.height(8.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            OutlinedButton(
                                onClick = {
                                    if (isProUser) onExportPdfReport() else onOpenPaywall()
                                },
                                modifier = Modifier.weight(1f),
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                Icon(imageVector = Icons.Default.PictureAsPdf, contentDescription = null, tint = Color(0xFFEF4444), modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("PDF " + if (!isProUser) "🔒" else "")
                            }

                            OutlinedButton(
                                onClick = {
                                    if (isProUser) onExportExcelReport() else onOpenPaywall()
                                },
                                modifier = Modifier.weight(1f),
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                Icon(imageVector = Icons.Default.TableChart, contentDescription = null, tint = Color(0xFF10B981), modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("Excel " + if (!isProUser) "🔒" else "")
                            }
                        }
                    }
                }

                // 5. SMS Bank Listener Sub-Card
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = Color(0xFF10B981).copy(alpha = 0.1f)
                    )
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Default.Payment,
                            contentDescription = null,
                            tint = Color(0xFF10B981),
                            modifier = Modifier.size(28.dp)
                        )

                        Spacer(modifier = Modifier.width(10.dp))

                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = getString("settings_sms_listener_title"),
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFF059669)
                            )
                            Text(
                                text = getString("settings_sms_listener_subtitle"),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }

                        Spacer(modifier = Modifier.width(6.dp))

                        Button(
                            onClick = {
                                if (isProUser) onScanSms() else onOpenPaywall()
                            },
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = Color(0xFF10B981)
                            )
                        ) {
                            Text(if (isProUser) getString("dashboard_scan_sms") else "فحص SMS 🔒", fontSize = 12.sp)
                        }
                    }
                }
            }
        }

        // =========================================================================
        // CARD 2: 2. الاشتراك والكود الترويجي (Subscription & Promo Code)
        // =========================================================================
        item {
            AccordionCard(
                title = getString("settings_card_2"),
                icon = Icons.Default.Star,
                isExpanded = expandedCardIndex == 1,
                onHeaderClick = {
                    expandedCardIndex = if (expandedCardIndex == 1) null else 1
                }
            ) {
                // 1. Wafer Pro Status Card
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = if (isProUser) Color(0xFFFFFBEB) else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f)
                    ),
                    border = androidx.compose.foundation.BorderStroke(
                        1.5.dp,
                        if (isProUser) Color(0xFFF59E0B) else MaterialTheme.colorScheme.outline.copy(alpha = 0.2f)
                    )
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(38.dp)
                                    .clip(CircleShape)
                                    .background(if (isProUser) Color(0xFFF59E0B) else Color(0xFF10B981)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Star,
                                    contentDescription = null,
                                    tint = Color.White,
                                    modifier = Modifier.size(22.dp)
                                )
                            }

                            Spacer(modifier = Modifier.width(12.dp))

                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = if (isProUser) getString("pro_badge_active") else getString("pro_title"),
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = if (isProUser) Color(0xFF92400E) else MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = if (isProUser && appliedPromoCode.isNotBlank()) "كود التفعيل: $appliedPromoCode" else getString("pro_one_time_desc"),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = if (isProUser) Color(0xFFB45309) else MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }

                        if (!isProUser) {
                            Spacer(modifier = Modifier.height(12.dp))
                            // "Buy Now" Button shows notice that purchasing via Google Play is unavailable
                            Button(
                                onClick = {
                                    Toast.makeText(
                                        context,
                                        getString("pro_google_play_unavailable"),
                                        Toast.LENGTH_LONG
                                    ).show()
                                },
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(12.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = Color(0xFF10B981)
                                )
                            ) {
                                Text(
                                    text = getString("pro_buy_now_btn"),
                                    fontWeight = FontWeight.Bold,
                                    color = Color.White
                                )
                            }
                        }
                    }
                }

                // 2. Dedicated Promo Code Input Card
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f)
                    )
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.Info,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = getString("pro_has_promo_code"),
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold
                            )
                        }

                        Spacer(modifier = Modifier.height(10.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            OutlinedTextField(
                                value = settingsPromoCodeInput,
                                onValueChange = { settingsPromoCodeInput = it },
                                placeholder = { Text(getString("pro_promo_placeholder")) },
                                singleLine = true,
                                modifier = Modifier.weight(1f),
                                shape = RoundedCornerShape(12.dp)
                            )

                            Spacer(modifier = Modifier.width(8.dp))

                            Button(
                                onClick = {
                                    if (settingsPromoCodeInput.isNotBlank()) {
                                        val (success, msg) = onApplyPromoCode(settingsPromoCodeInput)
                                        Toast.makeText(context, msg, Toast.LENGTH_LONG).show()
                                        if (success) {
                                            settingsPromoCodeInput = ""
                                        }
                                    }
                                },
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                Text(getString("pro_apply_btn"))
                            }
                        }
                    }
                }
            }
        }

        // =========================================================================
        // CARD 3: 3. التنبيهات والأمان (Notifications & Security)
        // =========================================================================
        item {
            AccordionCard(
                title = getString("settings_card_3"),
                icon = Icons.Default.Notifications,
                isExpanded = expandedCardIndex == 2,
                onHeaderClick = {
                    expandedCardIndex = if (expandedCardIndex == 2) null else 2
                }
            ) {
                // 1. Daily Expense Reminder Option
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f)
                    )
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.weight(1f)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Notifications,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary
                                )
                                Spacer(modifier = Modifier.width(10.dp))
                                Column {
                                    Text(
                                        text = getString("notifications_daily_title"),
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Text(
                                        text = getString("notifications_daily_desc"),
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }

                            Switch(
                                checked = isDailyNotificationEnabled,
                                onCheckedChange = { onToggleDailyNotification(it) }
                            )
                        }

                        if (isDailyNotificationEnabled) {
                            Spacer(modifier = Modifier.height(10.dp))
                            Divider(color = MaterialTheme.colorScheme.surfaceVariant)
                            Spacer(modifier = Modifier.height(10.dp))

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(
                                        imageVector = Icons.Default.Schedule,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = getString("notifications_time_label"),
                                        style = MaterialTheme.typography.bodySmall,
                                        fontWeight = FontWeight.Medium
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = formattedTime,
                                        style = MaterialTheme.typography.bodyMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                }

                                OutlinedButton(
                                    onClick = { showTimePicker = true },
                                    shape = RoundedCornerShape(12.dp)
                                ) {
                                    Text("تغيير الوقت", fontSize = 12.sp)
                                }
                            }
                        }
                    }
                }

                // 2. Biometric Security Lock Option
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f)
                    )
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                            Icon(
                                imageVector = Icons.Default.Fingerprint,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary
                            )
                            Spacer(modifier = Modifier.width(10.dp))
                            Column {
                                Text(
                                    text = getString("settings_biometric_title"),
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = getString("settings_biometric_desc"),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }

                        Switch(
                            checked = isBiometricEnabled,
                            onCheckedChange = { checked ->
                                if (checked && activity != null) {
                                    biometricAuthManager.showBiometricPrompt(
                                        activity = activity,
                                        onSuccess = { onToggleBiometric(true) },
                                        onError = { err ->
                                            Toast.makeText(context, err, Toast.LENGTH_SHORT).show()
                                        }
                                    )
                                } else {
                                    onToggleBiometric(false)
                                }
                            }
                        )
                    }
                }
            }
        }

        // =========================================================================
        // CARD 4: 4. المظهر واللغة (Appearance & Language)
        // =========================================================================
        item {
            AccordionCard(
                title = getString("settings_card_4"),
                icon = Icons.Default.ColorLens,
                isExpanded = expandedCardIndex == 3,
                onHeaderClick = {
                    expandedCardIndex = if (expandedCardIndex == 3) null else 3
                }
            ) {
                // 1. Language & Currency Selectors
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f)
                    )
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        // Language Dropdown
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Default.Language,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary
                                )
                                Spacer(modifier = Modifier.width(10.dp))
                                Text(
                                    text = getString("settings_language"),
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold
                                )
                            }

                            ExposedDropdownMenuBox(
                                expanded = expandedLangMenu,
                                onExpandedChange = { expandedLangMenu = !expandedLangMenu }
                            ) {
                                val displayLang = when (currentLanguage) {
                                    "ar" -> "العربية"
                                    "en" -> "English"
                                    "fr" -> "Français"
                                    "es" -> "Español"
                                    else -> "العربية"
                                }
                                OutlinedTextField(
                                    value = displayLang,
                                    onValueChange = {},
                                    readOnly = true,
                                    trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expandedLangMenu) },
                                    modifier = Modifier
                                        .menuAnchor()
                                        .width(140.dp),
                                    shape = RoundedCornerShape(12.dp)
                                )
                                ExposedDropdownMenu(
                                    expanded = expandedLangMenu,
                                    onDismissRequest = { expandedLangMenu = false }
                                ) {
                                    DropdownMenuItem(
                                        text = { Text("العربية (Arabic)") },
                                        onClick = {
                                            onChangeLanguage("ar")
                                            expandedLangMenu = false
                                        }
                                    )
                                    DropdownMenuItem(
                                        text = { Text("English") },
                                        onClick = {
                                            onChangeLanguage("en")
                                            expandedLangMenu = false
                                        }
                                    )
                                    DropdownMenuItem(
                                        text = { Text("Français") },
                                        onClick = {
                                            onChangeLanguage("fr")
                                            expandedLangMenu = false
                                        }
                                    )
                                    DropdownMenuItem(
                                        text = { Text("Español") },
                                        onClick = {
                                            onChangeLanguage("es")
                                            expandedLangMenu = false
                                        }
                                    )
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(10.dp))
                        Divider(color = MaterialTheme.colorScheme.surfaceVariant)
                        Spacer(modifier = Modifier.height(10.dp))

                        // Currency Dropdown
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Default.Payment,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary
                                )
                                Spacer(modifier = Modifier.width(10.dp))
                                Text(
                                    text = getString("settings_currency"),
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold
                                )
                            }

                            ExposedDropdownMenuBox(
                                expanded = expandedCurrencyMenu,
                                onExpandedChange = { expandedCurrencyMenu = !expandedCurrencyMenu }
                            ) {
                                val displayCurr = when (currentCurrencyCode) {
                                    "JOD" -> getString("curr_jod")
                                    "USD" -> getString("curr_usd")
                                    "EUR" -> getString("curr_eur")
                                    "SAR" -> getString("curr_sar")
                                    "AED" -> getString("curr_aed")
                                    "KWD" -> getString("curr_kwd")
                                    "EGP" -> getString("curr_egp")
                                    "QAR" -> getString("curr_qar")
                                    "BHD" -> getString("curr_bhd")
                                    "OMR" -> getString("curr_omr")
                                    else -> currentCurrencyCode
                                }
                                OutlinedTextField(
                                    value = displayCurr,
                                    onValueChange = {},
                                    readOnly = true,
                                    trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expandedCurrencyMenu) },
                                    modifier = Modifier
                                        .menuAnchor()
                                        .width(150.dp),
                                    shape = RoundedCornerShape(12.dp)
                                )
                                ExposedDropdownMenu(
                                    expanded = expandedCurrencyMenu,
                                    onDismissRequest = { expandedCurrencyMenu = false }
                                ) {
                                    listOf(
                                        "JOD" to getString("curr_label_jod"),
                                        "USD" to getString("curr_label_usd"),
                                        "EUR" to getString("curr_label_eur"),
                                        "SAR" to getString("curr_label_sar"),
                                        "AED" to getString("curr_label_aed"),
                                        "KWD" to getString("curr_label_kwd"),
                                        "EGP" to getString("curr_label_egp"),
                                        "QAR" to getString("curr_label_qar"),
                                        "BHD" to getString("curr_label_bhd"),
                                        "OMR" to getString("curr_label_omr")
                                    ).forEach { (code, label) ->
                                        DropdownMenuItem(
                                            text = { Text(label) },
                                            onClick = {
                                                onChangeCurrency(code)
                                                expandedCurrencyMenu = false
                                            }
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                // 2. Theme Mode & Palette Option
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f)
                    )
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Text(
                            text = getString("settings_theme_mode"),
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold
                        )

                        Spacer(modifier = Modifier.height(8.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            listOf(
                                Triple("SYSTEM", getString("theme_mode_system"), Icons.Default.BrightnessAuto),
                                Triple("DARK", getString("theme_mode_dark"), Icons.Default.DarkMode),
                                Triple("LIGHT", getString("theme_mode_light"), Icons.Default.LightMode)
                            ).forEach { (mode, label, icon) ->
                                val isSelected = currentThemeMode == mode
                                Surface(
                                    shape = RoundedCornerShape(12.dp),
                                    color = if (isSelected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surface,
                                    border = androidx.compose.foundation.BorderStroke(
                                        width = if (isSelected) 2.dp else 1.dp,
                                        color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline.copy(alpha = 0.2f)
                                    ),
                                    modifier = Modifier
                                        .weight(1f)
                                        .clip(RoundedCornerShape(12.dp))
                                        .clickable { onChangeThemeMode(mode) }
                                ) {
                                    Row(
                                        modifier = Modifier.padding(vertical = 10.dp, horizontal = 8.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.Center
                                    ) {
                                        Icon(
                                            imageVector = icon,
                                            contentDescription = null,
                                            tint = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                                            modifier = Modifier.size(16.dp)
                                        )
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text(
                                            text = label,
                                            style = MaterialTheme.typography.bodySmall,
                                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                                            color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(12.dp))

                        Text(
                            text = getString("settings_theme_color"),
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold
                        )

                        Spacer(modifier = Modifier.height(8.dp))

                        LazyRow(
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            items(themeColorOptions) { option ->
                                val isSelected = currentThemeColorHex.equals(option.hex, ignoreCase = true)
                                val isEmerald = option.hex.equals("#10B981", ignoreCase = true)
                                val optionColor = try {
                                    Color(android.graphics.Color.parseColor(option.hex))
                                } catch (_: Exception) {
                                    MaterialTheme.colorScheme.primary
                                }

                                Box(
                                    modifier = Modifier
                                        .size(42.dp)
                                        .clip(CircleShape)
                                        .background(optionColor)
                                        .border(
                                            width = if (isSelected) 3.dp else 0.dp,
                                            color = if (isSelected) MaterialTheme.colorScheme.onSurface else Color.Transparent,
                                            shape = CircleShape
                                        )
                                        .clickable {
                                            if (isEmerald || isProUser) {
                                                onChangeThemeColor(option.hex)
                                            } else {
                                                onOpenPaywall()
                                            }
                                        },
                                    contentAlignment = Alignment.Center
                                ) {
                                    if (isSelected) {
                                        Icon(
                                            imageVector = Icons.Default.Check,
                                            contentDescription = null,
                                            tint = Color.White,
                                            modifier = Modifier.size(20.dp)
                                        )
                                    } else if (!isEmerald && !isProUser) {
                                        Icon(
                                            imageVector = Icons.Default.Lock,
                                            contentDescription = null,
                                            tint = Color.White.copy(alpha = 0.85f),
                                            modifier = Modifier.size(16.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        // =========================================================================
        // CARD 5: 5. الراتب وحول التطبيق (Salary & About App)
        // =========================================================================
        item {
            AccordionCard(
                title = getString("settings_card_5"),
                icon = Icons.Default.Info,
                isExpanded = expandedCardIndex == 4,
                onHeaderClick = {
                    expandedCardIndex = if (expandedCardIndex == 4) null else 4
                }
            ) {
                // 1. Monthly Salary & Payday Settings
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f)
                    )
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Text(
                            text = getString("salary_title"),
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold
                        )

                        Spacer(modifier = Modifier.height(8.dp))

                        OutlinedTextField(
                            value = salaryInput,
                            onValueChange = { salaryInput = it },
                            label = { Text(getString("salary_amount_label")) },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(12.dp)
                        )

                        Spacer(modifier = Modifier.height(10.dp))

                        Text(
                            text = "${getString("salary_payday_label")}: $selectedPayday",
                            style = MaterialTheme.typography.bodySmall,
                            fontWeight = FontWeight.Medium
                        )

                        Slider(
                            value = selectedPayday.toFloat(),
                            onValueChange = { selectedPayday = it.toInt() },
                            valueRange = 1f..31f,
                            steps = 29,
                            modifier = Modifier.fillMaxWidth()
                        )

                        Spacer(modifier = Modifier.height(8.dp))

                        Button(
                            onClick = {
                                val amount = salaryInput.toDoubleOrNull() ?: 1000.0
                                onUpdateSalary(amount, currentCurrencyCode, selectedPayday)
                                Toast.makeText(context, getString("salary_save_success"), Toast.LENGTH_SHORT).show()
                            },
                            modifier = Modifier.fillMaxWidth().defaultMinSize(minHeight = 48.dp),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Text(getString("salary_save_btn"), maxLines = 1)
                        }
                    }
                }

                // 2. About App & Reset Data Sub-Card
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f)
                    )
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Text(
                            text = "Wafer - وَفِّر v1.1.0",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold
                        )

                        Text(
                            text = getString("about_app_desc"),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )

                        Spacer(modifier = Modifier.height(6.dp))

                        Text(
                            text = getString("developer_credit"),
                            style = MaterialTheme.typography.bodySmall,
                            fontWeight = FontWeight.Medium,
                            color = MaterialTheme.colorScheme.primary
                        )

                        Spacer(modifier = Modifier.height(12.dp))

                        OutlinedButton(
                            onClick = { showClearConfirmDialog = true },
                            modifier = Modifier.fillMaxWidth().defaultMinSize(minHeight = 48.dp),
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.outlinedButtonColors(
                                contentColor = MaterialTheme.colorScheme.error
                            )
                        ) {
                            Icon(imageVector = Icons.Default.Delete, contentDescription = null, tint = MaterialTheme.colorScheme.error)
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(getString("clear_data_btn"), maxLines = 1)
                        }
                    }
                }
            }
        }

        item { Spacer(modifier = Modifier.height(24.dp)) }
    }

    // JSON Import Text Dialog
    if (showImportDialog) {
        AlertDialog(
            onDismissRequest = { showImportDialog = false },
            title = { Text(getString("settings_import_title")) },
            text = {
                Column {
                    Text(
                        text = getString("settings_import_desc"),
                        style = MaterialTheme.typography.bodySmall
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    OutlinedTextField(
                        value = importJsonText,
                        onValueChange = { importJsonText = it },
                        modifier = Modifier.fillMaxWidth(),
                        maxLines = 6,
                        placeholder = { Text("Paste JSON string here...") }
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (importJsonText.isNotBlank()) {
                            onImportBackupJson(importJsonText)
                            showImportDialog = false
                            importJsonText = ""
                        }
                    }
                ) {
                    Text(getString("settings_import_confirm_btn"))
                }
            },
            dismissButton = {
                TextButton(onClick = { showImportDialog = false }) {
                    Text(getString("cancel"))
                }
            }
        )
    }

    // Clear All Data Confirmation Dialog
    if (showClearConfirmDialog) {
        AlertDialog(
            onDismissRequest = { showClearConfirmDialog = false },
            title = { Text(getString("clear_data_dialog_title")) },
            text = {
                Text(getString("clear_data_dialog_desc"))
            },
            confirmButton = {
                Button(
                    onClick = {
                        onClearData()
                        showClearConfirmDialog = false
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.error
                    )
                ) {
                    Text(getString("clear_data_confirm_btn"))
                }
            },
            dismissButton = {
                TextButton(onClick = { showClearConfirmDialog = false }) {
                    Text(getString("dashboard_cancel"))
                }
            }
        )
    }
}

@Composable
private fun AccordionCard(
    title: String,
    icon: ImageVector,
    isExpanded: Boolean,
    onHeaderClick: () -> Unit,
    content: @Composable ColumnScope.() -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            // Header Row
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onHeaderClick() }
                    .padding(18.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f)
                ) {
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.6f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = icon,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Text(
                        text = title,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }

                Icon(
                    imageVector = if (isExpanded) Icons.Default.KeyboardArrowUp else Icons.Default.KeyboardArrowDown,
                    contentDescription = if (isExpanded) "Collapse" else "Expand",
                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            AnimatedVisibility(
                visible = isExpanded,
                enter = fadeIn() + expandVertically(),
                exit = fadeOut() + shrinkVertically()
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 14.dp, end = 14.dp, bottom = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Divider(color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f))
                    content()
                }
            }
        }
    }
}
