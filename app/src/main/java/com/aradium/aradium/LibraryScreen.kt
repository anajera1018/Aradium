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
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.LibraryBooks
import androidx.compose.material.icons.automirrored.filled.Sort
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.LibraryMusic
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material3.Button
import androidx.compose.material3.Checkbox
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LocalContentColor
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
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.StrokeCap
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
            // Three dot menu for selected items: only shown when one or more items are selected
            if (tabSelected.isNotEmpty()) {
                SelectionMenu(
                    selectedTab = selectedTab,
                    selectedSongs = songs.orEmpty().filter { it.id in tabSelected },
                    selectedPlaylists = playlists.orEmpty().filter { it.id in tabSelected },
                    viewModel = viewModel
                )
            }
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

// Three dot menu next to the select-all box. Acts on every selected item in the open tab.
// Songs tab: Delete All, Add All to, Favorite/Unfavorite All
// Playlists tab: Delete All
// Favorites tab: Delete All, Add All to, Unfavorite All
@Composable
fun SelectionMenu(
    selectedTab: Int,
    selectedSongs: List<Song>,
    selectedPlaylists: List<Playlist>,
    viewModel: MusicViewModel
) {
    val playlists by viewModel.playlists.collectAsState()
    var expanded by remember { mutableStateOf(false) }
    var showPlaylists by remember { mutableStateOf(false) }
    var showDelete by remember { mutableStateOf(false) }
    val isPlaylistTab = selectedTab == 1
    val allFavorited = selectedSongs.isNotEmpty() && selectedSongs.all { it.favorite }

    Box {
        IconButton(onClick = {
            showPlaylists = false
            expanded = true
        }) {
            Icon(Icons.Filled.MoreVert, contentDescription = "More")
        }
        DropdownMenu(
            expanded = expanded,
            onDismissRequest = {
                expanded = false
                showPlaylists = false
            }
        ) {
            if (showPlaylists) {
                // Playlist picker for "Add All to", with a back arrow at the top left
                IconButton(onClick = { showPlaylists = false }) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                }
                val list = playlists.orEmpty()
                if (list.isEmpty()) {
                    DropdownMenuItem(
                        text = { Text("You don't have any playlists yet.") },
                        onClick = {},
                        enabled = false
                    )
                }
                list.forEach { playlist ->
                    DropdownMenuItem(
                        text = { Text(playlist.name) },
                        onClick = {
                            selectedSongs.forEach { viewModel.addToPlaylist(playlist.id, it.id) }
                            expanded = false
                            showPlaylists = false
                        }
                    )
                }
            } else {
                DropdownMenuItem(
                    text = { Text("Delete All") },
                    leadingIcon = { Icon(Icons.Filled.Delete, null) },
                    onClick = {
                        expanded = false
                        showDelete = true
                    }
                )
                if (!isPlaylistTab) {
                    DropdownMenuItem(
                        text = { Text("Add All to") },
                        leadingIcon = { Icon(Icons.Filled.Add, null) },
                        onClick = { showPlaylists = true }
                    )
                    if (allFavorited) {
                        DropdownMenuItem(
                            text = { Text("Unfavorite All") },
                            leadingIcon = { UnfavoriteIcon() },
                            onClick = {
                                expanded = false
                                selectedSongs.forEach { viewModel.updateSong(it.copy(favorite = false)) }
                            }
                        )
                    } else {
                        DropdownMenuItem(
                            text = { Text("Favorite All") },
                            leadingIcon = { Icon(Icons.Filled.FavoriteBorder, null) },
                            onClick = {
                                expanded = false
                                selectedSongs.forEach { viewModel.updateSong(it.copy(favorite = true)) }
                            }
                        )
                    }
                }
            }
        }
    }

    if (showDelete) {
        if (isPlaylistTab) {
            ConfirmDialog(
                title = "Delete playlists?",
                message = "${selectedPlaylists.size} playlist(s) will be deleted. Your songs will stay in the library.",
                onConfirm = {
                    selectedPlaylists.forEach { viewModel.deletePlaylist(it) }
                    showDelete = false
                },
                onDismiss = { showDelete = false }
            )
        } else {
            ConfirmDialog(
                title = "Delete songs?",
                message = "${selectedSongs.size} song(s) will be removed from your library and playlists. The files on your phone are not deleted.",
                onConfirm = {
                    selectedSongs.forEach { viewModel.deleteSong(it) }
                    showDelete = false
                },
                onDismiss = { showDelete = false }
            )
        }
    }
}

// Heart icon with a slash through it (used for "Unfavorite All")
@Composable
fun UnfavoriteIcon() {
    val color = LocalContentColor.current
    Icon(
        Icons.Filled.FavoriteBorder,
        contentDescription = null,
        modifier = Modifier.drawWithContent {
            drawContent()
            drawLine(
                color = color,
                start = Offset(size.width * 0.12f, size.height * 0.12f),
                end = Offset(size.width * 0.88f, size.height * 0.88f),
                strokeWidth = 2.dp.toPx(), // Style: slash thickness
                cap = StrokeCap.Round
            )
        }
    )
}

// Three dot menu for a single playlist in the Playlists tab
@Composable
fun PlaylistMenu(playlist: Playlist, viewModel: MusicViewModel) {
    var expanded by remember { mutableStateOf(false) }
    var showEdit by remember { mutableStateOf(false) }
    var showDelete by remember { mutableStateOf(false) }

    Box {
        IconButton(onClick = { expanded = true }) {
            Icon(Icons.Filled.MoreVert, contentDescription = "More")
        }
        DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
            DropdownMenuItem(
                text = { Text("Edit") },
                leadingIcon = { Icon(Icons.Filled.Edit, null) },
                onClick = {
                    expanded = false
                    showEdit = true
                }
            )
            DropdownMenuItem(
                text = { Text("Delete") },
                leadingIcon = { Icon(Icons.Filled.Delete, null) },
                onClick = {
                    expanded = false
                    showDelete = true
                }
            )
        }
    }

    if (showEdit) {
        PlaylistDialog(
            title = "Edit playlist",
            startName = playlist.name,
            startDescription = playlist.description,
            onSave = { name, description ->
                viewModel.updatePlaylist(playlist.copy(name = name.trim(), description = description.trim()))
                showEdit = false
            },
            onDismiss = { showEdit = false }
        )
    }

    if (showDelete) {
        ConfirmDialog(
            title = "Delete playlist?",
            message = "\"${playlist.name}\" will be deleted. Your songs will stay in the library.",
            onConfirm = {
                viewModel.deletePlaylist(playlist)
                showDelete = false
            },
            onDismiss = { showDelete = false }
        )
    }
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
                        Checkbox(
                            checked = song.id in selected,
                            onCheckedChange = { checked ->
                                onSelectionChange(if (checked) selectedIds + song.id else selectedIds - song.id)
                            }
                        )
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
                            Checkbox(
                                checked = playlist.id in selected,
                                onCheckedChange = { checked ->
                                    onSelectionChange(if (checked) selectedIds + playlist.id else selectedIds - playlist.id)
                                }
                            )
                            PlaylistMenu(playlist, viewModel)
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
