// File Package name
package com.aradium.aradium

// Import basic tools
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.Language
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathFillType
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.PathBuilder
import androidx.compose.ui.graphics.vector.path
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp

// Draws a plain box with square corners
private fun PathBuilder.squareBox(left: Float, top: Float, right: Float, bottom: Float) {
    // Start top left
    moveTo(left, top)
    // Line to top right
    horizontalLineTo(right)
    // Line down to bottom right
    verticalLineTo(bottom)
    // Line to bottom left
    horizontalLineTo(left)
    // Close back to start
    close()
}

// Hard drive icon: wide thin box, top half full, bottom half empty with small light
private val HardDriveIcon: ImageVector by lazy {
    // Drawing area: wide and thin (36 x 14)
    ImageVector.Builder(
        name = "HardDrive",
        defaultWidth = 36.dp,
        defaultHeight = 14.dp,
        viewportWidth = 36f,
        viewportHeight = 14f
    ).apply {
        // EvenOdd: each inner box flips filled/empty
        path(fill = SolidColor(Color.Black), pathFillType = PathFillType.EvenOdd) {
            // Whole drive (filled)
            squareBox(1f, 1f, 35f, 13f)
            // Bottom half (cut out, empty)
            squareBox(2.4f, 7f, 33.6f, 11.6f)
            // Small light, bottom right (filled)
            squareBox(28.6f, 8.6f, 31.6f, 10f)
        }
    }.build()
}

@Composable
// One storage line, e.g. "Songs - 12.3 Mb" (unit slightly faded)
private fun StorageLine(label: String, bytes: Long, bold: Boolean = false) {
    // Number + unit (unit in current language)
    val (number, unit) = sizeParts(bytes)
    // Full translated line
    val line = t(label, "$number $unit")
    // Where the unit sits in the line
    val unitStart = line.lastIndexOf(unit)
    // Faded color for the unit
    val fadedColor = LocalContentColor.current.copy(alpha = 0.6f)
    // Line text
    Text(
        buildAnnotatedString {
            // Unit not found: show plain line
            if (unitStart < 0) {
                append(line)
            } else {
                // Text before unit
                append(line.substring(0, unitStart))
                // Unit (faded)
                withStyle(SpanStyle(color = fadedColor)) { append(unit) }
                // Text after unit
                append(line.substring(unitStart + unit.length))
            }
        },
        // Bold for Total
        fontWeight = if (bold) FontWeight.Bold else null
    )
}

@Composable
// Function for User Screen
fun UserScreen(viewModel: MusicViewModel) {
    // Gets saved settings
    val settings by viewModel.settings.collectAsState()
    // Gets song list
    val songs by viewModel.songs.collectAsState()
    // Gets playlist list
    val playlists by viewModel.playlists.collectAsState()
    // Name being typed (starts as saved name)
    var name by rememberSaveable(settings.userName) { mutableStateOf(settings.userName) }
    // Is "Clear History?" popup open
    var showClear by remember { mutableStateOf(false) }
    // Is language list open
    var showLanguages by remember { mutableStateOf(false) }

    // Song list (empty if none)
    val songList = songs ?: emptyList()
    // Length of all songs added up
    val totalTime = songList.sumOf { it.duration }

    // Storage used (null while adding up)
    var storage by remember { mutableStateOf<StorageInfo?>(null) }
    // Re-add up whenever songs or playlists change
    LaunchedEffect(songs, playlists) {
        storage = viewModel.calculateStorage(songList, playlists.orEmpty())
    }

    // Stacks items vertically
    Column(
        // Fill screen, scrollable, space around edges
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp)
    ) {
        // Page title (bold, large text)
        Text(t("User"), style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)

        // ---------- Account ----------
        SectionTitle("Account")
        // Grey box (color/shape from Theme.kt)
        Card(modifier = Modifier.fillMaxWidth()) {
            // Stacks box items, space inside box
            Column(modifier = Modifier.padding(16.dp)) {
                // Profile icon + name, centered vertically
                Row(verticalAlignment = Alignment.CenterVertically) {
                    // Profile icon (theme color, large)
                    Icon(
                        Icons.Filled.AccountCircle,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(48.dp)
                    )
                    // Horizontal gap
                    Spacer(Modifier.width(12.dp))
                    // Saved name ("Guest" if none)
                    Text(
                        if (settings.userName.isBlank()) t("Guest") else settings.userName,
                        style = MaterialTheme.typography.titleMedium
                    )
                }
                // Vertical gap
                Spacer(Modifier.height(12.dp))
                // Name text box (one line, full width)
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text(t("Your Name")) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                // Vertical gap
                Spacer(Modifier.height(8.dp))
                // Save button: saves typed name
                Button(onClick = { viewModel.setUserName(name) }) { Text(t("Save Name")) }
            }
        }

        // ---------- Settings ----------
        SectionTitle("Settings")
        // Grey box (color/shape from Theme.kt)
        Card(modifier = Modifier.fillMaxWidth()) {
            // Stacks box items, space inside box
            Column(modifier = Modifier.padding(16.dp)) {
                // Dark mode row: text left, switch right
                Row(verticalAlignment = Alignment.CenterVertically) {
                    // Text, takes leftover space
                    Text(t("Dark mode"), modifier = Modifier.weight(1f))
                    // On/off switch
                    Switch(
                        checked = settings.darkMode,
                        onCheckedChange = { viewModel.setDarkMode(it) }
                    )
                }
                // Vertical gap
                Spacer(Modifier.height(8.dp))
                // Language title: globe icon + bold "Language"
                Row(verticalAlignment = Alignment.CenterVertically) {
                    // Globe icon
                    Icon(Icons.Filled.Language, contentDescription = null)
                    // Horizontal gap
                    Spacer(Modifier.width(8.dp))
                    // Bold title
                    Text(t("Language"), fontWeight = FontWeight.Bold)
                }
                // Language picker: "⏷ English", tap to open/close list
                Row(
                    // Tappable, space above/below, slightly faded
                    modifier = Modifier
                        .clickable { showLanguages = !showLanguages }
                        .padding(vertical = 8.dp)
                        .alpha(0.8f),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Dropdown arrow
                    Icon(Icons.Filled.ArrowDropDown, contentDescription = null)
                    // Current language name (in current language)
                    Text(t(languageNames[settings.language] ?: "English"))
                }
                // Language list, opens right below
                if (showLanguages) {
                    Column {
                        // One item per language: pick it, close list
                        languageNames.forEach { (code, languageName) ->
                            DropdownMenuItem(
                                text = { Text(t(languageName)) },
                                onClick = {
                                    viewModel.setLanguage(code)
                                    showLanguages = false
                                }
                            )
                        }
                    }
                }
            }
        }

        // ---------- Library ----------
        SectionTitle("Library")
        // Grey box (color/shape from Theme.kt)
        Card(modifier = Modifier.fillMaxWidth()) {
            // Stacks box items, space inside box
            Column(modifier = Modifier.padding(16.dp)) {
                // Library counts
                Text(t("Songs - %s", songList.size))
                Text(t("Playlists - %s", playlists?.size ?: 0))
                Text(t("Favorites - %s", songList.count { it.favorite }))
                Text(t("Total Time - %s", formatTime(totalTime)))
                // Vertical gap
                Spacer(Modifier.height(8.dp))
                // Clear History button: opens confirm popup
                OutlinedButton(onClick = { showClear = true }) { Text(t("Clear History")) }
            }
        }

        // ---------- Storage ----------
        SectionTitle("Storage")
        // Grey box (color/shape from Theme.kt)
        Card(modifier = Modifier.fillMaxWidth()) {
            // Stacks box items, space inside box
            Column(modifier = Modifier.padding(16.dp)) {
                // Current storage numbers
                val info = storage
                // Still adding up: show waiting text
                if (info == null) {
                    Text(t("Calculating..."))
                } else {
                    // Storage per type
                    StorageLine("Songs - %s", info.songs)
                    StorageLine("Art - %s", info.artwork)
                    StorageLine("Other - %s", info.other)
                    // Vertical gap
                    Spacer(Modifier.height(8.dp))
                    // Total (bold)
                    StorageLine("Total - %s", info.total, bold = true)
                    // Hard drive icon under Total (wide, thin)
                    Icon(HardDriveIcon, contentDescription = null, modifier = Modifier.size(width = 46.dp, height = 18.dp))
                }
            }
        }

        // ---------- About ----------
        SectionTitle("About")
        // Grey box (color/shape from Theme.kt)
        Card(modifier = Modifier.fillMaxWidth()) {
            // Stacks box items, space inside box
            Column(modifier = Modifier.padding(16.dp)) {
                // App name (bold)
                Text(t("Aradium"), fontWeight = FontWeight.Bold)
                // App info
                Text(t("Version 1.0"))
                Text(t("© 2027"))
                Text(t("Created By Anthony I. Najera"))
            }
        }
        // Vertical gap at bottom
        Spacer(Modifier.height(16.dp))
    }

    // If "Clear History?" popup is open
    if (showClear) {
        // Confirm: clears history, closes popup
        ConfirmDialog(
            title = "Clear History?",
            message = "Resets Recently Played and Most Played.",
            onConfirm = {
                viewModel.clearHistory()
                showClear = false
            },
            onDismiss = { showClear = false }
        )
    }
}
