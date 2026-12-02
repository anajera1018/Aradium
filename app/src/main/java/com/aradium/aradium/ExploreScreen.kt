// File Package name
package com.aradium.aradium

// Import basic tools
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.QueueMusic
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController

@Composable
// Function for Explore Screen
fun ExploreScreen(viewModel: MusicViewModel, navController: NavController) {
    // Gets song list
    val songs by viewModel.songs.collectAsState()
    // Gets playlist list
    val playlists by viewModel.playlists.collectAsState()
    // Gets player status
    val playerState by viewModel.playerState.collectAsState()
    // Text typed in search box (kept when leaving screen)
    var query by rememberSaveable { mutableStateOf("") }

    // Typed text without extra spaces
    val text = query.trim()
    // Songs matching title, artist, album, or genre (none if box empty)
    val songResults = if (text.isBlank()) emptyList() else (songs ?: emptyList()).filter {
        it.title.contains(text, ignoreCase = true) ||
            it.artist.contains(text, ignoreCase = true) ||
            it.album.contains(text, ignoreCase = true) ||
            it.genre.contains(text, ignoreCase = true)
    }
    // Playlists matching name (none if box empty)
    val playlistResults = if (text.isBlank()) emptyList() else (playlists ?: emptyList()).filter {
        it.name.contains(text, ignoreCase = true)
    }

    // Stacks items vertically
    Column(
        // Fill screen, add space around edges
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        // Page title (bold, large text)
        Text(t("Explore"), style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)

        // Search box (one line, full width)
        OutlinedTextField(
            value = query,
            onValueChange = { query = it },
            // Grey hint text when empty
            placeholder = { Text(t("Songs, artists, albums, playlists")) },
            // Search icon on left
            leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null) },
            // X button on right (only if text typed): clears box
            trailingIcon = {
                if (query.isNotEmpty()) {
                    IconButton(onClick = { query = "" }) {
                        Icon(Icons.Filled.Clear, contentDescription = "Clear")
                    }
                }
            },
            singleLine = true,
            // Full width, space above/below
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 12.dp)
        )

        // Nothing typed: show starting message
        if (text.isBlank()) {
            EmptyState("Explore your music library.", icon = Icons.Filled.Search)
        // Nothing found: show "No results" message
        } else if (songResults.isEmpty() && playlistResults.isEmpty()) {
            EmptyState(t("No results for \"%s\"", text), icon = Icons.Filled.Search)
        // Results found: show scrollable list
        } else {
            LazyColumn {
                // Playlist results (only if any)
                if (playlistResults.isNotEmpty()) {
                    // "Playlists" heading
                    item { SectionTitle("Playlists") }
                    // One row per playlist
                    items(playlistResults, key = { "p" + it.id }) { playlist ->
                        // Playlist row: tap to open playlist
                        Row(
                            // Full width, tappable, space above/below
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { navController.navigate("playlist/${playlist.id}") }
                                .padding(vertical = 10.dp),
                            // Center items vertically
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            // Playlist icon (theme color)
                            Icon(
                                Icons.AutoMirrored.Filled.QueueMusic,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary
                            )
                            // Horizontal gap
                            Spacer(Modifier.width(16.dp))
                            // Playlist name
                            Text(playlist.name)
                        }
                    }
                }
                // Song results (only if any)
                if (songResults.isNotEmpty()) {
                    // "Songs" heading
                    item { SectionTitle("Songs") }
                    // One row per song
                    itemsIndexed(songResults, key = { _, song -> "s" + song.id }) { index, song ->
                        // Song row: tap to play results from this song
                        SongRow(
                            song = song,
                            isCurrent = song.id == playerState.currentSongId,
                            onClick = { viewModel.playSongs(songResults, index) }
                        ) {
                            // Three-dot menu for the song
                            SongMenu(song, viewModel, navController)
                        }
                    }
                }
            }
        }
    }
}