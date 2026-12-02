package com.aradium.aradium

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

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val viewModel: MusicViewModel = viewModel()
            val settings by viewModel.settings.collectAsState()

            // Use saved language for all app text
            SideEffect { appLanguage = settings.language }

            // Loading screen when the app starts (shown once, then the app)
            var showLoading by rememberSaveable { mutableStateOf(true) }
            LaunchedEffect(Unit) {
                delay(1500) // Loading screen time in milliseconds
                showLoading = false
            }

            if (showLoading) {
                // Same light/dark mode as the start screen Android shows before this
                LoadingScreen(darkTheme = isSystemInDarkTheme())
            } else {
                AradiumTheme(darkTheme = settings.darkMode) { // Style: applies colors/shapes/fonts from Theme.kt
                    MainScreen(viewModel)
                }
            }
        }
    }
}
