package com.example.ui.components

import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.Category
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Receipt
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.outlined.AccountBalanceWallet
import androidx.compose.material.icons.outlined.BarChart
import androidx.compose.material.icons.outlined.Category
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Receipt
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp

sealed class NavTab(
    val route: String,
    val titleAr: String,
    val titleEn: String,
    val titleFr: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector
) {
    object Dashboard : NavTab("dashboard", "الرئيسية", "Home", "Accueil", Icons.Filled.Home, Icons.Outlined.Home)
    object Transactions : NavTab("transactions", "المعاملات", "Transactions", "Transactions", Icons.Filled.Receipt, Icons.Outlined.Receipt)
    object Analytics : NavTab("analytics", "التقارير", "Analytics", "Rapports", Icons.Filled.BarChart, Icons.Outlined.BarChart)
    object Categories : NavTab("categories", "الميزانية", "Budget", "Budget", Icons.Filled.Category, Icons.Outlined.Category)
    object Goals : NavTab("goals", "الأهداف", "Goals", "Objectifs", Icons.Filled.AccountBalanceWallet, Icons.Outlined.AccountBalanceWallet)
    object Settings : NavTab("settings", "الإعدادات", "Settings", "Paramètres", Icons.Filled.Settings, Icons.Outlined.Settings)
}

@Composable
fun WaferBottomNavBar(
    currentRoute: String,
    currentLanguage: String,
    onTabSelected: (NavTab) -> Unit,
    modifier: Modifier = Modifier
) {
    val tabs = listOf(
        NavTab.Dashboard,
        NavTab.Transactions,
        NavTab.Analytics,
        NavTab.Categories,
        NavTab.Goals,
        NavTab.Settings
    )

    NavigationBar(
        modifier = modifier.windowInsetsPadding(WindowInsets.navigationBars),
        containerColor = MaterialTheme.colorScheme.surface,
        tonalElevation = 8.dp
    ) {
        tabs.forEach { tab ->
            val isSelected = currentRoute == tab.route
            val label = when (currentLanguage) {
                "en" -> tab.titleEn
                "fr" -> tab.titleFr
                else -> tab.titleAr
            }

            NavigationBarItem(
                selected = isSelected,
                onClick = { onTabSelected(tab) },
                icon = {
                    Icon(
                        imageVector = if (isSelected) tab.selectedIcon else tab.unselectedIcon,
                        contentDescription = label
                    )
                },
                label = {
                    Text(
                        text = label,
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal
                    )
                },
                colors = NavigationBarItemDefaults.colors(
                    selectedIconColor = MaterialTheme.colorScheme.primary,
                    selectedTextColor = MaterialTheme.colorScheme.primary,
                    indicatorColor = MaterialTheme.colorScheme.primaryContainer
                )
            )
        }
    }
}
