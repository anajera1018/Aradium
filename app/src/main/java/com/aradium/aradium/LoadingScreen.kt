// File Package name
package com.aradium.aradium

// Import basic tools
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

// Times New Roman look-alike font (res/font/times_new_roman.ttf)
val TimesNewRoman = FontFamily(Font(R.font.times_new_roman))

@Composable
// Function for Loading Screen (shown when app starts)
fun LoadingScreen(darkTheme: Boolean) {
    // Background color: black in dark mode, white in light mode
    val background = if (darkTheme) Black else White
    // Logo and name color: white in dark mode, black in light mode
    val foreground = if (darkTheme) White else Black

    // Full screen box
    Box(
        // Fill screen, set background color
        modifier = Modifier
            .fillMaxSize()
            .background(background),
        // Center items on screen
        contentAlignment = Alignment.Center
    ) {
        // Colosseum logo
        Icon(
            painterResource(R.drawable.ic_colosseum),
            contentDescription = null,
            // Logo color
            tint = foreground,
            // Logo size
            modifier = Modifier.size(width = 102.dp, height = 72.dp)
        )
        // App name text
        Text(
            "Aradium.",
            // Text color
            color = foreground,
            // Times New Roman font
            fontFamily = TimesNewRoman,
            // Text size
            fontSize = 40.sp,
            // Moves name below the logo
            modifier = Modifier.offset(y = 76.dp)
        )
    }
}
