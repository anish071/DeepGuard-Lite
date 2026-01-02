package com.deepguardlite.ui.navigation

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.ui.graphics.vector.ImageVector

sealed class Screen(val route: String, val title: String, val icon: ImageVector? = null) {
    object Home : Screen("home", "Home", Icons.Default.Home)
    object Analysis : Screen("analysis", "Analysis")
    object Result : Screen("result", "Result")
    object Reports : Screen("reports", "Reports", Icons.Default.Description)
    object Settings : Screen("settings", "Settings", Icons.Default.Settings)
}
