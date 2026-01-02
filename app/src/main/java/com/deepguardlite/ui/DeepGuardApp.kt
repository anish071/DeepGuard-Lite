package com.deepguardlite.ui

import androidx.compose.foundation.layout.padding
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.deepguardlite.ui.analysis.AnalysisScreen
import com.deepguardlite.ui.home.HomeScreen
import com.deepguardlite.ui.navigation.BottomNavigationBar
import com.deepguardlite.ui.navigation.Screen
import com.deepguardlite.ui.report.ReportsScreen
import com.deepguardlite.ui.result.ResultScreen
import com.deepguardlite.ui.settings.SettingsScreen

@Composable
fun DeepGuardApp() {
    val navController = rememberNavController()
    
    Scaffold(
        bottomBar = {
            val navBackStackEntry by navController.currentBackStackEntryAsState()
            val currentRoute = navBackStackEntry?.destination?.route
            
            if (currentRoute in listOf(
                Screen.Home.route,
                Screen.Reports.route,
                Screen.Settings.route
            )) {
                BottomNavigationBar(navController = navController)
            }
        }
    ) { paddingValues ->
        NavigationGraph(
            navController = navController,
            modifier = Modifier.padding(paddingValues)
        )
    }
}

@Composable
fun NavigationGraph(
    navController: NavHostController,
    modifier: Modifier = Modifier
) {
    NavHost(
        navController = navController,
        startDestination = Screen.Home.route,
        modifier = modifier
    ) {
        composable(Screen.Home.route) {
            HomeScreen(navController = navController)
        }
        composable(Screen.Analysis.route) {
            AnalysisScreen(navController = navController)
        }
        composable("${Screen.Result.route}/{reportId}") { backStackEntry ->
            val reportId = backStackEntry.arguments?.getString("reportId")?.toLongOrNull()
            ResultScreen(
                reportId = reportId,
                navController = navController
            )
        }
        composable(Screen.Reports.route) {
            ReportsScreen(navController = navController)
        }
        composable(Screen.Settings.route) {
            SettingsScreen()
        }
    }
}
