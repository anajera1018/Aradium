// File Package name
package com.aradium.aradium

// Import basic tools
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Shuffle
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.path
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import androidx.navigation.NavGraph.Companion.findStartDestination

// Bookshelf icon (side view): books standing on a shelf, last one leaning
private val BookshelfIcon: ImageVector by lazy {
    // Drawing area (24 x 24)
    ImageVector.Builder(
        name = "Bookshelf",
        defaultWidth = 24.dp,
        defaultHeight = 24.dp,
        viewportWidth = 24f,
        viewportHeight = 24f
    ).apply {
        // Solid shapes
        path(fill = SolidColor(Color.Black)) {
            // Book 1 (tall)
            moveTo(3f, 5f)
            horizontalLineTo(6f)
            verticalLineTo(19f)
            horizontalLineTo(3f)
            close()
            // Book 2 (short)
            moveTo(7f, 8f)
            horizontalLineTo(10f)
            verticalLineTo(19f)
            horizontalLineTo(7f)
            close()
            // Book 3 (tallest, thin)
            moveTo(11f, 4f)
            horizontalLineTo(13.5f)
            verticalLineTo(19f)
            horizontalLineTo(11f)
            close()
            // Book 4 (leaning right)
            moveTo(14.5f, 19f)
            lineTo(17.3f, 19f)
            lineTo(21f, 8.6f)
            lineTo(18.4f, 7.6f)
            close()
            // Shelf under the books
            moveTo(2f, 20f)
            horizontalLineTo(22f)
            verticalLineTo(21.5f)
            horizontalLineTo(2f)
            close()
        }
    }.build()
}

@Composable
// Function for Home Screen
fun HomeScreen(viewModel: MusicViewModel, navController: NavController) {
    // Gets song list
    val songs by viewModel.songs.collectAsState()
    // Gets saved settings (for user name)
    val settings by viewModel.settings.collectAsState()

    // Songs not loaded yet: show loading, stop
    val allSongs = songs
    if (allSongs == null) {
        LoadingState()
        return
    }

    // Last 10 played, newest first
    val recentlyPlayed = allSongs.filter { it.lastPlayed > 0 }.sortedByDescending { it.lastPlayed }.take(10)
    // Top 10 by play count
    val mostPlayed = allSongs.filter { it.playCount > 0 }.sortedByDescending { it.playCount }.take(10)
    // First 10 songs in list
    val recentlyAdded = allSongs.take(10)
    // All favorite songs
    val favorites = allSongs.filter { it.favorite }

    // Scrollable list of sections
    LazyColumn(
        // Fill screen, space on left/right
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp)
    ) {
        // Greeting title: "Welcome!" or "Hi, name!"
        item {
            Text(
                if (settings.userName.isBlank()) t("Welcome!") else t("Hi, %s!", settings.userName),
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(top = 16.dp)
            )
        }

        // No songs: show empty message + "Upload Music" button
        if (allSongs.isEmpty()) {
            item {
                EmptyState("Your library is empty.\nUpload some music to get started.", "Upload Music", icon = BookshelfIcon) {
                    // Open Create like a tab, so tapping Home again returns here
                    navController.navigate(Screen.Create.route) {
                        popUpTo(navController.graph.findStartDestination().id) {
                            saveState = true
                        }
                        launchSingleTop = true
                        restoreState = true
                    }
                }
            }
        // Has songs: show buttons + sections
        } else {
            // Play all + Shuffle buttons, side by side
            item {
                Row(modifier = Modifier.padding(top = 12.dp)) {
                    // Play all button (filled): plays every song
                    Button(onClick = { viewModel.playSongs(allSongs) }) {
                        Icon(Icons.Filled.PlayArrow, contentDescription = null)
                        // Horizontal gap
                        Spacer(Modifier.width(4.dp))
                        Text(t("Play all"))
                    }
                    // Horizontal gap
                    Spacer(Modifier.width(8.dp))
                    // Shuffle button (outlined): plays every song mixed
                    OutlinedButton(onClick = { viewModel.shuffleSongs(allSongs) }) {
                        Icon(Icons.Filled.Shuffle, contentDescription = null)
                        // Horizontal gap
                        Spacer(Modifier.width(4.dp))
                        Text(t("Shuffle"))
                    }
                }
            }
            // Recently Played row (only if any)
            if (recentlyPlayed.isNotEmpty()) {
                item { HomeSection("Recently Played", recentlyPlayed, viewModel) }
            }
            // Most Played row (only if any)
            if (mostPlayed.isNotEmpty()) {
                item { HomeSection("Most Played", mostPlayed, viewModel) }
            }
            // Recently Added row
            item { HomeSection("Recently Added", recentlyAdded, viewModel) }
            // Favorites row (only if any)
            if (favorites.isNotEmpty()) {
                item { HomeSection("Favorites", favorites, viewModel) }
            }
            // Vertical gap at bottom
            item { Spacer(Modifier.height(16.dp)) }
        }
    }
}

@Composable
// One Home section: title + side-scrolling song cards
fun HomeSection(title: String, songs: List<Song>, viewModel: MusicViewModel) {
    // Stacks title above cards
    Column {
        // Section title
        SectionTitle(title)
        // Side-scrolling row, gap between cards
        LazyRow(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            // One card per song: tap to play from this song
            itemsIndexed(songs) { index, song ->
                SongCard(song) { viewModel.playSongs(songs, index) }
            }
        }
    }
}