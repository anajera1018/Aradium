// File Package name
package com.aradium.aradium

// Import basic tools
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.LibraryMusic
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController

@Composable
// Function for Edit Song Screen
fun EditSongScreen(viewModel: MusicViewModel, navController: NavController, songId: Long) {
    // Gets the song being edited (null until loaded)
    val songFlow = remember(songId) { viewModel.getSong(songId) }
    val song by songFlow.collectAsState(initial = null)
    // Gets online search status
    val lookupState by viewModel.lookupState.collectAsState()
    // Gets playlist list
    val playlists by viewModel.playlists.collectAsState()

    // When leaving screen, clear online search
    DisposableEffect(Unit) {
        onDispose { viewModel.clearLookup() }
    }

    // If song not loaded yet, show spinner and stop
    val current = song
    if (current == null) {
        LoadingState()
        return
    }

    // Text box values, start with song's info (kept when screen rotates)
    var title by rememberSaveable(current.id) { mutableStateOf(current.title) }
    var artist by rememberSaveable(current.id) { mutableStateOf(current.artist) }
    var album by rememberSaveable(current.id) { mutableStateOf(current.album) }
    var genre by rememberSaveable(current.id) { mutableStateOf(current.genre) }
    var date by rememberSaveable(current.id) { mutableStateOf(current.date) }
    var description by rememberSaveable(current.id) { mutableStateOf(current.description) }
    // Favorite on/off
    var favorite by rememberSaveable(current.id) { mutableStateOf(current.favorite) }
    // Name of playlist song was just added to (null = none yet)
    var addedPlaylist by rememberSaveable(current.id) { mutableStateOf<String?>(null) }
    // Is delete popup open
    var showDelete by remember { mutableStateOf(false) }
    // Is playlist menu open
    var showPlaylists by remember { mutableStateOf(false) }
    // Is "new playlist" popup open
    var showCreatePlaylist by remember { mutableStateOf(false) }

    // Opens phone image picker, then sets picked image as cover
    val coverLauncher = rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { uri ->
        if (uri != null) {
            viewModel.setCover(current, uri)
        }
    }

    // Stacks items vertically: fill screen, scrollable, space around edges
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp)
    ) {
        // Top bar: back button + title
        Row(verticalAlignment = Alignment.CenterVertically) {
            // Back button: return to previous screen
            IconButton(onClick = { navController.popBackStack() }) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
            }
            // Page title (bold, large text)
            Text(t("Edit Song"), style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
        }

        // Vertical gap
        Spacer(Modifier.height(12.dp))

        // Cover row: image + cover buttons
        Row(verticalAlignment = Alignment.CenterVertically) {
            // Cover image (110dp)
            SongCover(current.coverUri, 110.dp)
            // Horizontal gap
            Spacer(Modifier.width(16.dp))
            // Cover buttons, stacked
            Column {
                // Filled button: pick new cover
                Button(onClick = { coverLauncher.launch("image/*") }) { Text(t("Change cover")) }
                // Text-only button: remove cover (only if song has one)
                if (current.coverUri != null) {
                    TextButton(onClick = { viewModel.setCover(current, null) }) { Text(t("Remove cover")) }
                }
            }
        }

        // Vertical gap
        Spacer(Modifier.height(12.dp))

        // One-line text boxes for song info
        SongTextField("Title", title) { title = it }
        SongTextField("Artist", artist) { artist = it }
        SongTextField("Album", album) { album = it }
        SongTextField("Genre", genre) { genre = it }
        SongTextField("Date", date) { date = it }
        // Description text box (3+ lines tall)
        OutlinedTextField(
            value = description,
            onValueChange = { description = it },
            label = { Text(t("Description")) },
            minLines = 3,
            modifier = Modifier.fillMaxWidth()
        )

        // Vertical gap
        Spacer(Modifier.height(8.dp))

        // "Add To" button + its playlist menu
        Box {
            // Outlined button, sharp corners: opens playlist menu
            OutlinedButton(
                onClick = { showPlaylists = true },
                shape = RectangleShape
            ) {
                val picked = addedPlaylist
                // Nothing added yet: show "+ Add To"
                if (picked == null) {
                    Icon(Icons.Filled.Add, contentDescription = null)
                    // Horizontal gap
                    Spacer(Modifier.width(4.dp))
                    Text(t("Add To"))
                // Already added: show that playlist's name
                } else {
                    Text(picked)
                }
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
                // One item per playlist: add song, remember name, close menu
                list.forEach { playlist ->
                    DropdownMenuItem(
                        text = { Text(playlist.name) },
                        // Playlist cover (music icon if none)
                        leadingIcon = { SongCover(playlist.coverUri, 32.dp, Icons.Filled.LibraryMusic) },
                        onClick = {
                            viewModel.addToPlaylist(playlist.id, current.id)
                            addedPlaylist = playlist.name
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

        // Favorite row: heart button + label
        Row(verticalAlignment = Alignment.CenterVertically) {
            // Heart button: flips favorite (filled = on, outline = off)
            IconButton(onClick = { favorite = !favorite }) {
                Icon(
                    if (favorite) Icons.Filled.Favorite else Icons.Filled.FavoriteBorder,
                    contentDescription = if (favorite) "Unfavorite" else "Favorite"
                )
            }
            Text(t("Favorite"))
        }

        // Vertical gap
        Spacer(Modifier.height(8.dp))

        // Grey box for online search (color/shape from Theme.kt)
        Card(modifier = Modifier.fillMaxWidth()) {
            // Stacks box items, space inside box
            Column(modifier = Modifier.padding(16.dp)) {
                // Box title (bold)
                Text(t("Find song info online."), fontWeight = FontWeight.Bold)
                // Hint (small text)
                Text(t("Uses the name and artist above."), style = MaterialTheme.typography.bodySmall)
                // Vertical gap
                Spacer(Modifier.height(8.dp))
                // Outlined button: search online (off while searching or no title)
                OutlinedButton(
                    onClick = { viewModel.lookupSong(title, artist) },
                    enabled = !lookupState.isLoading && title.isNotBlank()
                ) {
                    Text(t("Search Online"))
                }

                // If searching, show small spinner
                if (lookupState.isLoading) {
                    CircularProgressIndicator(modifier = Modifier.size(24.dp))
                }

                // If there is an error, show it in red
                val error = lookupState.error
                if (error != null) {
                    Text(t(error), color = MaterialTheme.colorScheme.error)
                }

                // If a result was found
                val result = lookupState.result
                if (result != null) {
                    // Vertical gap
                    Spacer(Modifier.height(8.dp))
                    // Song name - artist ("?" if missing)
                    Text("${result.trackName ?: "?"} - ${result.artistName ?: "?"}")
                    // Album + year (small text)
                    Text(
                        "${result.collectionName ?: ""} ${result.releaseDate?.take(4) ?: ""}",
                        style = MaterialTheme.typography.bodySmall
                    )
                    // Text-only button: fill boxes with found info
                    TextButton(onClick = {
                        // Use found info, keep old value if missing
                        title = result.trackName ?: title
                        artist = result.artistName ?: artist
                        album = result.collectionName ?: album
                        genre = result.primaryGenreName ?: genre
                        date = result.releaseDate?.take(10) ?: date
                        // If found cover art, save bigger version as cover
                        val art = result.artworkUrl100
                        if (art != null) {
                            viewModel.updateSong(current.copy(coverUri = art.replace("100x100", "600x600")))
                        }
                        // Clear search result
                        viewModel.clearLookup()
                    }) {
                        Text(t("Use this info"))
                    }
                }
            }
        }

        // Vertical gap
        Spacer(Modifier.height(16.dp))

        // Bottom buttons: Save + Delete
        Row {
            // Filled button: save changes, go back
            Button(onClick = {
                viewModel.updateSong(
                    current.copy(
                        // Blank title keeps old title
                        title = title.trim().ifBlank { current.title },
                        // Blank artist becomes "Unknown Artist"
                        artist = artist.trim().ifBlank { "Unknown Artist" },
                        album = album.trim(),
                        genre = genre.trim(),
                        date = date.trim(),
                        description = description.trim(),
                        favorite = favorite
                    )
                )
                navController.popBackStack()
            }) {
                Text(t("Save"))
            }
            // Horizontal gap
            Spacer(Modifier.width(8.dp))
            // Outlined button: opens delete popup
            OutlinedButton(onClick = { showDelete = true }) { Text(t("Delete")) }
        }

        // Vertical gap at bottom
        Spacer(Modifier.height(16.dp))
    }

    // If "new playlist" popup is open
    if (showCreatePlaylist) {
        // Empty form: save creates playlist
        PlaylistDialog(
            title = "Add Playlist",
            startName = "",
            startDescription = "",
            onSave = { name, playlistDescription ->
                viewModel.createPlaylist(name, playlistDescription)
                showCreatePlaylist = false
            },
            onDismiss = { showCreatePlaylist = false }
        )
    }

    // If delete popup is open
    if (showDelete) {
        // Ask before deleting: yes deletes song and goes back
        ConfirmDialog(
            title = "Delete song?",
            message = t("\"%s\" will be removed from your library and playlists.", current.title),
            onConfirm = {
                showDelete = false
                viewModel.deleteSong(current)
                navController.popBackStack()
            },
            onDismiss = { showDelete = false }
        )
    }
}

@Composable
// One-line text box with a label, full width
private fun SongTextField(label: String, value: String, onValueChange: (String) -> Unit) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        label = { Text(t(label)) },
        singleLine = true,
        modifier = Modifier.fillMaxWidth()
    )
}