// File Package name
package com.aradium.aradium

// Import basic tools
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.PlaylistAdd
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.LibraryMusic
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.SkipNext
import androidx.compose.material.icons.filled.SkipPrevious
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import coil.compose.AsyncImage

@Composable
// Song cover image (music icon box if no cover)
fun SongCover(coverUri: String?, size: Dp, icon: ImageVector = Icons.Filled.MusicNote) {
    // If song has a cover
    if (coverUri != null) {
        // Show cover image
        AsyncImage(
            model = coverUri,
            contentDescription = "Cover",
            // Crop image to fill box
            contentScale = ContentScale.Crop,
            // Cover size, square corners (0.dp)
            modifier = Modifier
                .size(size)
                .clip(RoundedCornerShape(0.dp))
        )
    // If no cover
    } else {
        // Grey square box, centered content
        Box(
            // Cover size, square corners (0.dp), grey background
            modifier = Modifier
                .size(size)
                .clip(RoundedCornerShape(0.dp))
                .background(MaterialTheme.colorScheme.surfaceVariant),
            contentAlignment = Alignment.Center
        ) {
            // Icon in middle (theme color, half box size)
            Icon(
                icon,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(size / 2)
            )
        }
    }
}

@Composable
// One song in a list: cover, title, artist, extra buttons
fun SongRow(
    song: Song,
    isCurrent: Boolean,
    icon: ImageVector = Icons.Filled.MusicNote,
    onClick: () -> Unit,
    actions: @Composable () -> Unit = {}
) {
    // Lines items up side by side, centered vertically
    Row(
        // Full width, tappable, space above and below
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() }
            .padding(vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        // Song cover
        SongCover(song.coverUri, 50.dp, icon)
        // Horizontal gap
        Spacer(Modifier.width(12.dp))
        // Title and artist stacked, takes leftover space
        Column(modifier = Modifier.weight(1f)) {
            // Song title (bold, theme color if playing, one line)
            Text(
                song.title,
                fontWeight = FontWeight.Bold,
                color = if (isCurrent) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            // Artist and length, e.g. "Artist • 3:45" (small, one line)
            Text(
                song.artist + if (song.duration > 0) " • " + formatTime(song.duration) else "",
                style = MaterialTheme.typography.bodySmall,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
        // Extra buttons on the right (if any)
        actions()
    }
}

@Composable
// Song box: big cover with title and artist below
fun SongCard(song: Song, onClick: () -> Unit) {
    // Stacks items vertically, fixed width, tappable
    Column(
        modifier = Modifier
            .width(130.dp)
            .clickable { onClick() }
    ) {
        // Song cover
        SongCover(song.coverUri, 130.dp)
        // Vertical gap
        Spacer(Modifier.height(4.dp))
        // Song title (bold, one line)
        Text(song.title, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
        // Artist (small, one line)
        Text(song.artist, style = MaterialTheme.typography.bodySmall, maxLines = 1, overflow = TextOverflow.Ellipsis)
    }
}

@Composable
// Three dot menu for a song: Edit, Favorite, Add to playlist, Delete
fun SongMenu(song: Song, viewModel: MusicViewModel, navController: NavController) {
    // Menu open or closed
    var expanded by remember { mutableStateOf(false) }
    // Showing playlist picker page instead of main menu
    var showPlaylists by remember { mutableStateOf(false) }
    // "New playlist" popup open
    var showCreatePlaylist by remember { mutableStateOf(false) }
    // "Delete song?" popup open
    var showDelete by remember { mutableStateOf(false) }

    // Holds button and menu together
    Box {
        // Three dot button: opens main menu
        IconButton(onClick = {
            showPlaylists = false
            expanded = true
        }) {
            Icon(Icons.Filled.MoreVert, contentDescription = "More")
        }
        // Drop down menu
        DropdownMenu(
            expanded = expanded,
            // Tap outside: close menu
            onDismissRequest = {
                expanded = false
                showPlaylists = false
            }
        ) {
            // Playlist picker page
            if (showPlaylists) {
                PlaylistPickerItems(
                    viewModel = viewModel,
                    // Back arrow: return to main menu
                    onBack = { showPlaylists = false },
                    // Playlist tapped: add song, close menu
                    onPick = { playlist ->
                        viewModel.addToPlaylist(playlist.id, song.id)
                        expanded = false
                        showPlaylists = false
                    },
                    // "+ Playlist" tapped: close menu, open popup
                    onNewPlaylist = {
                        expanded = false
                        showPlaylists = false
                        showCreatePlaylist = true
                    }
                )
            // Main menu page
            } else {
                // Edit: opens Edit Song Screen
                DropdownMenuItem(
                    text = { Text(t("Edit")) },
                    leadingIcon = { Icon(Icons.Filled.Edit, null) },
                    onClick = {
                        expanded = false
                        navController.navigate("edit/${song.id}")
                    }
                )
                // Favorite: adds or removes from favorites
                DropdownMenuItem(
                    text = { Text(t(if (song.favorite) "Remove from favorites" else "Add to favorites")) },
                    leadingIcon = { Icon(if (song.favorite) Icons.Filled.Favorite else Icons.Filled.FavoriteBorder, null) },
                    onClick = {
                        expanded = false
                        viewModel.toggleFavorite(song)
                    }
                )
                // Add to playlist: switches to playlist picker page
                DropdownMenuItem(
                    text = { Text(t("Add to playlist")) },
                    leadingIcon = { Icon(Icons.AutoMirrored.Filled.PlaylistAdd, null) },
                    onClick = { showPlaylists = true }
                )
                // Delete: opens "Delete song?" popup
                DropdownMenuItem(
                    text = { Text(t("Delete")) },
                    leadingIcon = { Icon(Icons.Filled.Delete, null) },
                    onClick = {
                        expanded = false
                        showDelete = true
                    }
                )
            }
        }
    }

    // If "new playlist" popup open
    if (showCreatePlaylist) {
        // Show popup, close when done
        AddPlaylistDialog(viewModel) { showCreatePlaylist = false }
    }

    // If "Delete song?" popup open
    if (showDelete) {
        // Ask before deleting
        ConfirmDialog(
            title = "Delete song?",
            message = t("\"%s\" will be removed from your library and playlists. The file on your phone is not deleted.", song.title),
            // Yes: delete song, close popup
            onConfirm = {
                viewModel.deleteSong(song)
                showDelete = false
            },
            // Cancel: close popup
            onDismiss = { showDelete = false }
        )
    }
}

@Composable
// Playlist picker page inside a three dot menu: Back, playlists, + Playlist
fun PlaylistPickerItems(
    viewModel: MusicViewModel,
    onBack: () -> Unit,
    onPick: (Playlist) -> Unit,
    onNewPlaylist: () -> Unit
) {
    // Gets playlist list
    val playlists by viewModel.playlists.collectAsState()
    // Back arrow: return to main menu
    IconButton(onClick = onBack) {
        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
    }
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
    // One item per playlist
    list.forEach { playlist ->
        DropdownMenuItem(
            text = { Text(playlist.name) },
            // Playlist cover (music icon if none)
            leadingIcon = { SongCover(playlist.coverUri, 32.dp, Icons.Filled.LibraryMusic) },
            onClick = { onPick(playlist) }
        )
    }
    // "+ Playlist": opens "new playlist" popup
    DropdownMenuItem(
        text = { Text(t("Playlist")) },
        leadingIcon = { Icon(Icons.Filled.Add, null) },
        onClick = onNewPlaylist
    )
}

@Composable
// "Add Playlist" popup: empty form, save creates playlist
fun AddPlaylistDialog(viewModel: MusicViewModel, onDismiss: () -> Unit) {
    PlaylistDialog(
        title = "Add Playlist",
        startName = "",
        startDescription = "",
        // Save: create playlist, close popup
        onSave = { name, description ->
            viewModel.createPlaylist(name, description)
            onDismiss()
        },
        onDismiss = onDismiss
    )
}

@Composable
// Playlist popup form: name, description, Save and Cancel
fun PlaylistDialog(
    title: String,
    startName: String,
    startDescription: String,
    onSave: (String, String) -> Unit,
    onDismiss: () -> Unit
) {
    // Typed name (starts with given name)
    var name by remember { mutableStateOf(startName) }
    // Typed description (starts with given description)
    var description by remember { mutableStateOf(startDescription) }

    // Popup box
    AlertDialog(
        // Tap outside: close popup
        onDismissRequest = onDismiss,
        // Popup title
        title = { Text(t(title)) },
        // Popup content
        text = {
            // Stacks text boxes vertically
            Column {
                // Name box (one line)
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text(t("Name")) },
                    singleLine = true
                )
                // Vertical gap
                Spacer(Modifier.height(8.dp))
                // Description box
                OutlinedTextField(
                    value = description,
                    onValueChange = { description = it },
                    label = { Text(t("Description")) }
                )
            }
        },
        // Text-only Save button (off if name is empty)
        confirmButton = {
            TextButton(onClick = { onSave(name, description) }, enabled = name.isNotBlank()) {
                Text(t("Save"))
            }
        },
        // Text-only Cancel button: close popup
        dismissButton = {
            TextButton(onClick = onDismiss) { Text(t("Cancel")) }
        }
    )
}

@Composable
// Yes or Cancel popup (e.g. "Delete song?")
fun ConfirmDialog(title: String, message: String, onConfirm: () -> Unit, onDismiss: () -> Unit) {
    AlertDialog(
        // Tap outside: close popup
        onDismissRequest = onDismiss,
        // Popup title
        title = { Text(t(title)) },
        // Popup message
        text = { Text(t(message)) },
        // Yes button: do the action
        confirmButton = { TextButton(onClick = onConfirm) { Text(t("Yes")) } },
        // Cancel button: close popup
        dismissButton = { TextButton(onClick = onDismiss) { Text(t("Cancel")) } }
    )
}

@Composable
// Spinning loading circle in middle of screen
fun LoadingState() {
    // Fill screen, center content
    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        CircularProgressIndicator()
    }
}

@Composable
// Empty page message: icon, text, optional button
fun EmptyState(
    message: String,
    buttonText: String? = null,
    icon: ImageVector = Icons.Filled.MusicNote,
    iconSize: Dp = 64.dp,
    onClick: () -> Unit = {}
) {
    // Stacks items vertically, centered
    Column(
        // Full width, space around edges
        modifier = Modifier
            .fillMaxWidth()
            .padding(32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        // Icon (theme color)
        Icon(
            icon,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.primary,
            modifier = Modifier.size(iconSize)
        )
        // Vertical gap
        Spacer(Modifier.height(12.dp))
        // Message text (centered)
        Text(t(message), textAlign = TextAlign.Center)
        // If button wanted
        if (buttonText != null) {
            // Vertical gap
            Spacer(Modifier.height(12.dp))
            // Filled button
            Button(onClick = onClick) { Text(t(buttonText)) }
        }
    }
}

@Composable
// Small player above bottom tabs: progress bar, song, controls
fun MiniPlayer(song: Song, playerState: PlayerState, viewModel: MusicViewModel, onClick: () -> Unit) {
    // Grey background
    Surface(color = MaterialTheme.colorScheme.surfaceVariant) {
        // Stacks bar and song row vertically
        Column {
            // Song length (used to turn bar spot into time)
            val duration = playerState.duration
            // How far into song (0 to 1)
            val progress = if (duration > 0) playerState.position.toFloat() / duration else 0f
            // Spot while dragging the bar (0 to 1, null when not dragging)
            var dragFraction by remember { mutableStateOf<Float?>(null) }

            // Thin progress line
            LinearProgressIndicator(
                // Show drag spot while dragging, else real progress
                progress = { dragFraction ?: progress },
                modifier = Modifier
                    .fillMaxWidth()
                    // Tap on bar: jump to that spot
                    .pointerInput(duration) {
                        detectTapGestures { offset ->
                            if (duration > 0) {
                                val fraction = (offset.x / size.width).coerceIn(0f, 1f)
                                viewModel.seekTo((fraction * duration).toLong())
                            }
                        }
                    }
                    // Drag along bar: move spot, jump there on release
                    .pointerInput(duration) {
                        detectHorizontalDragGestures(
                            // Drag starts: set spot under finger
                            onDragStart = { offset ->
                                dragFraction = (offset.x / size.width).coerceIn(0f, 1f)
                            },
                            // Drag ends: jump to spot, stop dragging
                            onDragEnd = {
                                val fraction = dragFraction
                                if (fraction != null && duration > 0) {
                                    viewModel.seekTo((fraction * duration).toLong())
                                }
                                dragFraction = null
                            },
                            // Drag cancelled: stop dragging
                            onDragCancel = { dragFraction = null },
                            // Finger moves: move spot along with it
                            onHorizontalDrag = { change, dx ->
                                change.consume()
                                dragFraction = ((dragFraction ?: 0f) + dx / size.width).coerceIn(0f, 1f)
                            }
                        )
                    }
            )

            // Song row: tap opens full player
            Row(
                // Full width, tappable, space around edges
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onClick() }
                    .padding(horizontal = 12.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Song cover
                SongCover(song.coverUri, 42.dp)
                // Horizontal gap
                Spacer(Modifier.width(12.dp))
                // Title and artist stacked, takes leftover space
                Column(modifier = Modifier.weight(1f)) {
                    // Song title (bold, one line)
                    Text(song.title, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    // Artist (small, one line)
                    Text(song.artist, style = MaterialTheme.typography.bodySmall, maxLines = 1, overflow = TextOverflow.Ellipsis)
                }
                // Previous song button
                IconButton(onClick = { viewModel.previous() }) {
                    Icon(Icons.Filled.SkipPrevious, contentDescription = "Previous")
                }
                // Play or pause button (icon shows what tap will do)
                IconButton(onClick = { viewModel.togglePlay() }) {
                    Icon(
                        if (playerState.isPlaying) Icons.Filled.Pause else Icons.Filled.PlayArrow,
                        contentDescription = "Play or pause"
                    )
                }
                // Next song button
                IconButton(onClick = { viewModel.next() }) {
                    Icon(Icons.Filled.SkipNext, contentDescription = "Next")
                }
            }
        }
    }
}

@Composable
// Section heading (bold, large text)
fun SectionTitle(text: String) {
    Text(
        t(text),
        style = MaterialTheme.typography.titleLarge,
        fontWeight = FontWeight.Bold,
        // Space above and below
        modifier = Modifier.padding(top = 16.dp, bottom = 8.dp)
    )
}
