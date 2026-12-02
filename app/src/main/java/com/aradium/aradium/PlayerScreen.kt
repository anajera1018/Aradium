// File Package name
package com.aradium.aradium

// Import basic tools
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.LibraryMusic
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Repeat
import androidx.compose.material.icons.filled.RepeatOne
import androidx.compose.material.icons.filled.Shuffle
import androidx.compose.material.icons.filled.SkipNext
import androidx.compose.material.icons.filled.SkipPrevious
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.media3.common.Player
import androidx.navigation.NavController

// Allows custom round slider pointer (experimental feature)
@OptIn(ExperimentalMaterial3Api::class)
@Composable
// Function for Player Screen
fun PlayerScreen(viewModel: MusicViewModel, navController: NavController) {
    // Gets song list
    val songs by viewModel.songs.collectAsState()
    // Gets player status
    val playerState by viewModel.playerState.collectAsState()
    // Gets playlist list
    val playlists by viewModel.playlists.collectAsState()
    // Seek bar spot while dragging (null when not dragging)
    var dragPosition by remember { mutableStateOf<Float?>(null) }
    // Is playlist menu open
    var showPlaylists by remember { mutableStateOf(false) }
    // Is "new playlist" popup open
    var showCreatePlaylist by remember { mutableStateOf(false) }

    // Finds playing song
    val song = songs?.find { it.id == playerState.currentSongId }

    // Stacks items vertically
    Column(
        // Fill screen, scrollable, space around edges
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(24.dp),
        // Center items horizontally
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Top row, full width
        Row(modifier = Modifier.fillMaxWidth()) {
            // Back button: returns to last page
            IconButton(onClick = { navController.popBackStack() }) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
            }
        }

        // If nothing is playing, show message and stop
        if (song == null) {
            EmptyState("Nothing is playing right now.")
            return@Column
        }

        // Vertical gap
        Spacer(Modifier.height(16.dp))
        // Large cover art
        SongCover(song.coverUri, 280.dp)
        // Vertical gap
        Spacer(Modifier.height(24.dp))

        // Song info + buttons, side by side, centered vertically
        Row(verticalAlignment = Alignment.CenterVertically) {
            // Song text, takes leftover space
            Column(modifier = Modifier.weight(1f)) {
                // Song title (large, bold, max 2 lines)
                Text(
                    song.title,
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                // Artist name
                Text(song.artist, style = MaterialTheme.typography.bodyLarge)
                // Album name (only if it has one, small)
                if (song.album.isNotBlank()) {
                    Text(song.album, style = MaterialTheme.typography.bodySmall)
                }
            }

            // Plus button + its playlist menu
            Box {
                // Plus button: opens playlist menu
                IconButton(onClick = { showPlaylists = true }) {
                    Icon(Icons.Filled.Add, contentDescription = "Add to playlist")
                }
                // Pop-up playlist menu
                DropdownMenu(expanded = showPlaylists, onDismissRequest = { showPlaylists = false }) {
                    // Playlist list (empty if none)
                    val list = playlists.orEmpty()
                    // If no playlists, show greyed-out message
                    if (list.isEmpty()) {
                        DropdownMenuItem(
                            text = { Text(t("You don't have any playlists yet.")) },
                            onClick = {},
                            enabled = false
                        )
                    }
                    // One item per playlist: add song, close menu
                    list.forEach { playlist ->
                        DropdownMenuItem(
                            text = { Text(playlist.name) },
                            // Playlist cover (music icon if none)
                            leadingIcon = { SongCover(playlist.coverUri, 32.dp, Icons.Filled.LibraryMusic) },
                            onClick = {
                                viewModel.addToPlaylist(playlist.id, song.id)
                                showPlaylists = false
                            }
                        )
                    }
                    // "+ Playlist": opens "new playlist" popup
                    DropdownMenuItem(
                        text = { Text(t("Playlist")) },
                        leadingIcon = { Icon(Icons.Filled.Add, null) },
                        onClick = {
                            showPlaylists = false
                            showCreatePlaylist = true
                        }
                    )
                }
            }

            // Heart button: flips favorite
            IconButton(onClick = { viewModel.toggleFavorite(song) }) {
                // Filled heart (theme color) if favorite, outline if not
                Icon(
                    if (song.favorite) Icons.Filled.Favorite else Icons.Filled.FavoriteBorder,
                    contentDescription = "Favorite",
                    tint = if (song.favorite) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface
                )
            }
        }

        // Song description (only if it has one, small, full width)
        if (song.description.isNotBlank()) {
            Text(
                song.description,
                style = MaterialTheme.typography.bodySmall,
                textAlign = TextAlign.Start,
                modifier = Modifier.fillMaxWidth()
            )
        }

        // Vertical gap
        Spacer(Modifier.height(16.dp))

        // Song length (at least 1 to avoid empty range)
        val duration = playerState.duration.toFloat().coerceAtLeast(1f)
        // Seek bar (colors from Theme.kt)
        Slider(
            // Drag spot if dragging, else current spot
            value = (dragPosition ?: playerState.position.toFloat()).coerceIn(0f, duration),
            // While dragging: remember spot
            onValueChange = { dragPosition = it },
            // On release: jump to spot, stop dragging
            onValueChangeFinished = {
                dragPosition?.let { viewModel.seekTo(it.toLong()) }
                dragPosition = null
            },
            // Bar goes from start to end of song
            valueRange = 0f..duration,
            // Round dot pointer (theme color)
            thumb = {
                Box(
                    modifier = Modifier
                        .size(16.dp)
                        .background(MaterialTheme.colorScheme.primary, CircleShape)
                )
            }
        )

        // Time row: current time left, total time right
        Row(modifier = Modifier.fillMaxWidth()) {
            // Current time, takes leftover space
            Text(formatTime(dragPosition?.toLong() ?: playerState.position), modifier = Modifier.weight(1f))
            // Total time
            Text(formatTime(playerState.duration))
        }

        // Vertical gap
        Spacer(Modifier.height(16.dp))

        // Control buttons, evenly spaced, centered vertically
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Shuffle button: theme color if on, grey if off
            IconButton(onClick = { viewModel.toggleShuffle() }) {
                Icon(
                    Icons.Filled.Shuffle,
                    contentDescription = "Shuffle",
                    tint = if (playerState.shuffle) MaterialTheme.colorScheme.primary else Color.Gray
                )
            }

            // Previous button
            IconButton(onClick = { viewModel.previous() }) {
                Icon(Icons.Filled.SkipPrevious, contentDescription = "Previous", modifier = Modifier.size(36.dp))
            }

            // Big round play/pause button
            FilledIconButton(onClick = { viewModel.togglePlay() }, modifier = Modifier.size(72.dp)) {
                // Pause icon if playing, play icon if not
                Icon(
                    if (playerState.isPlaying) Icons.Filled.Pause else Icons.Filled.PlayArrow,
                    contentDescription = "Play or pause",
                    modifier = Modifier.size(40.dp)
                )
            }

            // Next button
            IconButton(onClick = { viewModel.next() }) {
                Icon(Icons.Filled.SkipNext, contentDescription = "Next", modifier = Modifier.size(36.dp))
            }

            // Repeat button: off (grey), all, or one
            IconButton(onClick = { viewModel.changeRepeat() }) {
                Icon(
                    if (playerState.repeatMode == Player.REPEAT_MODE_ONE) Icons.Filled.RepeatOne else Icons.Filled.Repeat,
                    contentDescription = "Repeat",
                    tint = if (playerState.repeatMode == Player.REPEAT_MODE_OFF) Color.Gray else MaterialTheme.colorScheme.primary
                )
            }
        }
    }

    // If "new playlist" popup is open
    if (showCreatePlaylist) {
        // Empty form: save creates playlist
        PlaylistDialog(
            title = "Add Playlist",
            startName = "",
            startDescription = "",
            onSave = { name, description ->
                viewModel.createPlaylist(name, description)
                showCreatePlaylist = false
            },
            onDismiss = { showCreatePlaylist = false }
        )
    }
}