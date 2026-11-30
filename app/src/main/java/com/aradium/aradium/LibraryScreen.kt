package com.aradium.aradium

import android.content.Intent
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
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
import androidx.compose.material.icons.automirrored.filled.LibraryBooks
import androidx.compose.material.icons.automirrored.filled.Sort
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.LibraryMusic
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material3.Button
import androidx.compose.material3.Checkbox
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TriStateCheckbox
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.state.ToggleableState
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController

val sortNames = mapOf(
    "date" to "Recently added",
    "title" to "Title",
    "artist" to "Artist"
)

@Composable
fun LibraryScreen(viewModel: MusicViewModel, navController: NavController) {
    var selectedTab by rememberSaveable { mutableIntStateOf(0) }
    val tabs = listOf("Songs", "Playlists", "Favorites")

    val songs by viewModel.songs.collectAsState()
    val playlists by viewModel.playlists.collectAsState()

    // Each tab keeps its own selection
    var selectedSongs by remember { mutableStateOf(emptySet<Long>()) }
    var selectedPlaylists by remember { mutableStateOf(emptySet<Long>()) }
    var selectedFavorites by remember { mutableStateOf(emptySet<Long>()) }

    // Items in the current tab, and which of them are selected
    val tabIds: Set<Long> = when (selectedTab) {
        0 -> songs.orEmpty().map { it.id }
        1 -> playlists.orEmpty().map { it.id }
        else -> songs.orEmpty().filter { it.favorite }.map { it.id }
    }.toSet()
    val tabSelected: Set<Long> = when (selectedTab) {
        0 -> selectedSongs
        1 -> selectedPlaylists
        else -> selectedFavorites
    } intersect tabIds

    Column(modifier = Modifier.fillMaxSize()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically // Layout: vertical alignment
        ) {
            Text(
                "Library",
                style = MaterialTheme.typography.headlineMedium, // Style: text size (headlineMedium)
                fontWeight = FontWeight.Bold, // Style: bold text
                modifier = Modifier
                    .weight(1f)
                    .padding(16.dp) // Layout: space around element
            )
            // Select all: top right corner of the screen, applies to the open tab
            Box(modifier = Modifier.padding(end = 8.dp)) { // Layout: space around element
                SelectAllCheckbox(
                    selectedCount = tabSelected.size,
                    totalCount = tabIds.size,
                    onToggle = {
                        val newSelection = if (tabIds.isNotEmpty() && tabSelected.size == tabIds.size) emptySet() else tabIds
                        when (selectedTab) {
                            0 -> selectedSongs = newSelection
                            1 -> selectedPlaylists = newSelection
                            else -> selectedFavorites = newSelection
                        }
                    }
                )
            }
        }
        TabRow(selectedTabIndex = selectedTab) { // Style: tab bar (colors from Theme.kt)
            tabs.forEachIndexed { index, name ->
                Tab(
                    selected = selectedTab == index,
                    onClick = { selectedTab = index },
                    text = { Text(name) }
                )
            }
        }
        when (selectedTab) {
            0 -> SongsTab(viewModel, navController, false, selectedSongs) { selectedSongs = it }
            1 -> PlaylistsTab(viewModel, navController, selectedPlaylists) { selectedPlaylists = it }
            else -> SongsTab(viewModel, navController, true, selectedFavorites) { selectedFavorites = it }
        }
    }
}

// Select-all checkbox.
// Checked = everything selected, dash = some selected, empty = none selected.
@Composable
fun SelectAllCheckbox(selectedCount: Int, totalCount: Int, onToggle: () -> Unit) {
    val state = when {
        totalCount > 0 && selectedCount == totalCount -> ToggleableState.On
        selectedCount > 0 -> ToggleableState.Indeterminate
        else -> ToggleableState.Off
    }
    TriStateCheckbox(
        state = state,
        onClick = onToggle
    )
}

@Composable
fun SongsTab(
    viewModel: MusicViewModel,
    navController: NavController,
    onlyFavorites: Boolean,
    selectedIds: Set<Long>,
    onSelectionChange: (Set<Long>) -> Unit
) {
    val songs by viewModel.songs.collectAsState()
    val settings by viewModel.settings.collectAsState()
    val playerState by viewModel.playerState.collectAsState()
    var showSortMenu by remember { mutableStateOf(false) }

    val allSongs = songs
    if (allSongs == null) {
        LoadingState()
        return
    }

    val filtered = if (onlyFavorites) allSongs.filter { it.favorite } else allSongs
    val sorted = sortSongs(filtered, settings.sortOrder)

    if (sorted.isEmpty()) {
        if (onlyFavorites) {
            EmptyState("No favorites yet.", icon = Icons.Filled.Favorite)
        } else {
            EmptyState("No songs yet.", "Upload music") {
                navController.navigate(Screen.Create.route)
            }
        }
        return
    }

    val selected = selectedIds intersect sorted.map { it.id }.toSet()
    val rowIcon = if (onlyFavorites) Icons.Filled.Favorite else Icons.Filled.MusicNote

    Column(modifier = Modifier.fillMaxSize()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp), // Layout: space around element
            verticalAlignment = Alignment.CenterVertically // Layout: vertical alignment
        ) {
            Text("${sorted.size} songs", modifier = Modifier.weight(1f))
            Box {
                TextButton(onClick = { showSortMenu = true }) { // Style: text-only button
                    Icon(Icons.AutoMirrored.Filled.Sort, contentDescription = null)
                    Spacer(Modifier.width(4.dp)) // Layout: horizontal gap
                    Text(sortNames[settings.sortOrder] ?: "Sort")
                }
                DropdownMenu(expanded = showSortMenu, onDismissRequest = { showSortMenu = false }) {
                    sortNames.forEach { (key, name) ->
                        DropdownMenuItem(
                            text = { Text(name) },
                            onClick = {
                                viewModel.setSortOrder(key)
                                showSortMenu = false
                            }
                        )
                    }
                }
            }
        }
        LazyColumn(modifier = Modifier.padding(horizontal = 16.dp)) { // Layout: space around element
            itemsIndexed(sorted, key = { _, song -> song.id }) { index, song ->
                SongRow(
                    song = song,
                    isCurrent = song.id == playerState.currentSongId,
                    icon = rowIcon,
                    onClick = { viewModel.playSongs(sorted, index) }
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        if (selected.isNotEmpty()) {
                            Checkbox(
                                checked = song.id in selected,
                                onCheckedChange = { checked ->
                                    onSelectionChange(if (checked) selectedIds + song.id else selectedIds - song.id)
                                }
                            )
                        }
                        SongMenu(song, viewModel, navController)
                    }
                }
            }
        }
    }
}

@Composable
fun PlaylistsTab(
    viewModel: MusicViewModel,
    navController: NavController,
    selectedIds: Set<Long>,
    onSelectionChange: (Set<Long>) -> Unit
) {
    val playlists by viewModel.playlists.collectAsState()
    var showCreate by remember { mutableStateOf(false) }
    val context = LocalContext.current

    // Which playlist is waiting for a cover image from the picker
    var onCoverPicked by remember { mutableStateOf<((String) -> Unit)?>(null) }
    val coverPicker = rememberLauncherForActivityResult(
        ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) {
            // Keep access to the image after the app restarts
            try {
                context.contentResolver.takePersistableUriPermission(
                    uri, Intent.FLAG_GRANT_READ_URI_PERMISSION
                )
            } catch (_: SecurityException) {
            }
            onCoverPicked?.invoke(uri.toString())
        }
        onCoverPicked = null
    }

    val list = playlists
    if (list == null) {
        LoadingState()
        return
    }

    val selected = selectedIds intersect list.map { it.id }.toSet()

    Column(modifier = Modifier.fillMaxSize()) {
        Button( // Style: filled button
            onClick = { showCreate = true },
            modifier = Modifier.padding(16.dp) // Layout: space around element
        ) {
            Icon(Icons.Filled.Add, contentDescription = null)
            Spacer(Modifier.width(4.dp)) // Layout: horizontal gap
            Text("Playlist")
        }

        if (list.isEmpty()) {
            EmptyState("No playlists yet.", icon = Icons.AutoMirrored.Filled.LibraryBooks)
        } else {
            LazyColumn(modifier = Modifier.padding(horizontal = 16.dp)) { // Layout: space around element
                items(list, key = { it.id }) { playlist ->
                    Column {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { navController.navigate("playlist/${playlist.id}") }
                                .padding(vertical = 12.dp), // Layout: space around element
                            verticalAlignment = Alignment.CenterVertically // Layout: vertical alignment
                        ) {
                            // Tap the cover to choose custom artwork
                            Box(
                                modifier = Modifier.clickable {
                                    onCoverPicked = { uri -> viewModel.setPlaylistCover(playlist, uri) }
                                    coverPicker.launch(arrayOf("image/*"))
                                }
                            ) {
                                SongCover(playlist.coverUri, 50.dp, Icons.Filled.LibraryMusic) // Layout: cover size
                            }
                            Spacer(Modifier.width(16.dp)) // Layout: horizontal gap
                            Column(modifier = Modifier.weight(1f)) {
                                Text(playlist.name, fontWeight = FontWeight.Bold) // Style: bold text
                                if (playlist.description.isNotBlank()) {
                                    Text(playlist.description, style = MaterialTheme.typography.bodySmall) // Style: text size (bodySmall)
                                }
                            }
                            if (selected.isNotEmpty()) {
                                Checkbox(
                                    checked = playlist.id in selected,
                                    onCheckedChange = { checked ->
                                        onSelectionChange(if (checked) selectedIds + playlist.id else selectedIds - playlist.id)
                                    }
                                )
                            }
                        }
                        HorizontalDivider() // Style: divider line
                    }
                }
            }
        }
    }

    if (showCreate) {
        PlaylistDialog(
            title = "Add Playlist",
            startName = "",
            startDescription = "",
            onSave = { name, description ->
                viewModel.createPlaylist(name, description)
                showCreate = false
            },
            onDismiss = { showCreate = false }
        )
    }
}
