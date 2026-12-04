// File Package name
package com.aradium.aradium

// Import basic tools
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.lifecycle.viewmodel.compose.viewModel
import kotlinx.coroutines.delay

// App starting point (first thing Android opens)
class MainActivity : ComponentActivity() {
    // Runs when the app opens
    override fun onCreate(savedInstanceState: Bundle?) {
        // Basic Android setup
        super.onCreate(savedInstanceState)
        // Draw app behind status and nav bars
        enableEdgeToEdge()
        // Sets what is shown on screen
        setContent {
            // Gets app data and logic
            val viewModel: MusicViewModel = viewModel()
            // Gets saved settings (language, dark mode)
            val settings by viewModel.settings.collectAsState()

            // Use saved language for all app text
            SideEffect { appLanguage = settings.language }

            // Loading screen on or off (kept when screen rotates)
            var showLoading by rememberSaveable { mutableStateOf(true) }
            // Runs once when app starts
            LaunchedEffect(Unit) {
                // Wait 1.5 seconds (loading screen time)
                delay(1500)
                // Hide loading screen
                showLoading = false
            }

            // If still loading
            if (showLoading) {
                // Loading screen (matches phone light/dark mode)
                LoadingScreen(darkTheme = isSystemInDarkTheme())
            // When loading is done
            } else {
                // App colors, shapes, fonts (from Theme.kt), dark mode from settings
                AradiumTheme(darkTheme = settings.darkMode) {
                    // Main screen with bottom tabs
                    MainScreen(viewModel)
                }
            }
        }
    }
}