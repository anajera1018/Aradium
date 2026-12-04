// File Package name
package com.aradium.aradium

// Import basic tools
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

// ---------- Colors ----------
// The app's only colors. Change these to restyle the whole app.

// White
val White = Color(0xFFFFFFFF)
// Black
val Black = Color(0xFF000000)
// Light grey (boxes in light mode)
val LightGrey = Color(0xFFE0E0E0)
// Middle grey (borders, hints)
val MidGrey = Color(0xFF9E9E9E)
// Dark grey (boxes in dark mode)
val DarkGrey = Color(0xFF303030)

// ---------- Dark mode colors ----------
// ("on..." = text and icons on top of that color)
private val DarkColors = darkColorScheme(
    // Main buttons, sliders, active icons
    primary = White,
    onPrimary = Black,
    // Highlighted boxes
    primaryContainer = DarkGrey,
    onPrimaryContainer = White,
    inversePrimary = Black,
    // Less important items
    secondary = MidGrey,
    onSecondary = Black,
    // Selected tab bubble in bottom bar
    secondaryContainer = DarkGrey,
    onSecondaryContainer = White,
    // Extra accent items
    tertiary = MidGrey,
    onTertiary = Black,
    tertiaryContainer = DarkGrey,
    onTertiaryContainer = White,
    // Page background and page text
    background = Black,
    onBackground = White,
    // Surface background, normal text and icons
    surface = Black,
    onSurface = White,
    // Empty cover boxes, mini player, secondary text and icons
    surfaceVariant = DarkGrey,
    onSurfaceVariant = LightGrey,
    // Tint on raised items (black = no tint)
    surfaceTint = Black,
    // Popup messages (opposite colors)
    inverseSurface = White,
    inverseOnSurface = Black,
    // Error text
    error = LightGrey,
    onError = Black,
    errorContainer = DarkGrey,
    onErrorContainer = White,
    // Borders of text fields and outlined buttons
    outline = MidGrey,
    // Divider lines
    outlineVariant = DarkGrey,
    // Dark cover behind popups
    scrim = Black,
    // Brighter and dimmer surfaces
    surfaceBright = DarkGrey,
    surfaceDim = Black,
    // Box backgrounds, darkest to lightest
    surfaceContainerLowest = Black,
    surfaceContainerLow = Color(0xFF101010),
    // Bottom navigation bar
    surfaceContainer = Color(0xFF181818),
    // Dialogs and menus
    surfaceContainerHigh = Color(0xFF202020),
    // Cards
    surfaceContainerHighest = DarkGrey
)

// ---------- Light mode colors ----------
// ("on..." = text and icons on top of that color)
private val LightColors = lightColorScheme(
    // Main buttons, sliders, active icons
    primary = Black,
    onPrimary = White,
    // Highlighted boxes
    primaryContainer = LightGrey,
    onPrimaryContainer = Black,
    inversePrimary = White,
    // Less important items
    secondary = MidGrey,
    onSecondary = White,
    // Selected tab bubble in bottom bar
    secondaryContainer = LightGrey,
    onSecondaryContainer = Black,
    // Extra accent items
    tertiary = MidGrey,
    onTertiary = White,
    tertiaryContainer = LightGrey,
    onTertiaryContainer = Black,
    // Page background and page text
    background = White,
    onBackground = Black,
    // Surface background, normal text and icons
    surface = White,
    onSurface = Black,
    // Empty cover boxes, mini player, secondary text and icons
    surfaceVariant = LightGrey,
    onSurfaceVariant = DarkGrey,
    // Tint on raised items (white = no tint)
    surfaceTint = White,
    // Popup messages (opposite colors)
    inverseSurface = Black,
    inverseOnSurface = White,
    // Error text
    error = DarkGrey,
    onError = White,
    errorContainer = LightGrey,
    onErrorContainer = Black,
    // Borders of text fields and outlined buttons
    outline = MidGrey,
    // Divider lines
    outlineVariant = LightGrey,
    // Dark cover behind popups
    scrim = Black,
    // Brighter and dimmer surfaces
    surfaceBright = White,
    surfaceDim = LightGrey,
    // Box backgrounds, lightest to darkest
    surfaceContainerLowest = White,
    surfaceContainerLow = Color(0xFFF7F7F7),
    // Bottom navigation bar
    surfaceContainer = Color(0xFFF0F0F0),
    // Dialogs and menus
    surfaceContainerHigh = Color(0xFFEBEBEB),
    // Cards
    surfaceContainerHighest = LightGrey
)

// ---------- Shapes ----------
// Corner roundness for cards, dialogs, menus, text fields (0.dp = square)
private val AppShapes = Shapes(
    extraSmall = RoundedCornerShape(0.dp),
    small = RoundedCornerShape(0.dp),
    medium = RoundedCornerShape(0.dp),
    large = RoundedCornerShape(0.dp),
    extraLarge = RoundedCornerShape(0.dp)
)

// ---------- Fonts ----------
// Fonts and text sizes (Typography() = Android default)
private val AppTypography = Typography()

@Composable
// Applies app colors, shapes, and fonts to everything inside
fun AradiumTheme(darkTheme: Boolean, content: @Composable () -> Unit) {
    MaterialTheme(
        // Picks dark or light colors
        colorScheme = if (darkTheme) DarkColors else LightColors,
        // Corner shapes
        shapes = AppShapes,
        // Fonts
        typography = AppTypography,
        // Screens shown inside
        content = content
    )
}
