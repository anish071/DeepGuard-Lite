package com.deepguardlite.ui

import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.navigation.compose.rememberNavController
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.deepguardlite.ui.home.HomeScreen
import com.deepguardlite.ui.theme.DeepGuardLiteTheme
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class HomeScreenTest {
    
    @get:Rule
    val composeTestRule = createComposeRule()
    
    @Test
    fun homeScreen_displaysTitle() {
        composeTestRule.setContent {
            DeepGuardLiteTheme {
                HomeScreen(navController = rememberNavController())
            }
        }
        
        composeTestRule.onNodeWithText("DeepGuard Lite").assertIsDisplayed()
    }
    
    @Test
    fun homeScreen_displaysAnalysisOptions() {
        composeTestRule.setContent {
            DeepGuardLiteTheme {
                HomeScreen(navController = rememberNavController())
            }
        }
        
        composeTestRule.onNodeWithText("Analyze Video").assertIsDisplayed()
        composeTestRule.onNodeWithText("Analyze Audio").assertIsDisplayed()
    }
    
    @Test
    fun homeScreen_displaysViewReportsButton() {
        composeTestRule.setContent {
            DeepGuardLiteTheme {
                HomeScreen(navController = rememberNavController())
            }
        }
        
        composeTestRule.onNodeWithText("View Reports").assertIsDisplayed()
    }
}
