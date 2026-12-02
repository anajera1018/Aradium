// File Package name
package com.aradium.aradium

// Import basic tools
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
import androidx.compose.material.icons.filled.Remove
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
import androidx.navigation.NavGraph.Companion.findStartDestination

// Sort options: saved key -> name shown on screen
val sortNames = mapOf(
    "date" to "Order Added",
    "title" to "Name A-Z",
    "artist" to "Artist"
)

@Composable
// Function for Library Screen
fun LibraryScreen(viewModel: MusicViewModel, navController: NavController) {
    // Open tab number (kept when screen rotates)
    var selectedTab by rememberSaveable { mutableIntStateOf(0) }
    // Tab names
    val tabs = listOf("Songs", "Playlists", "Favorites")

    // Gets song list
    val songs by viewModel.songs.collectAsState()
    // Gets playlist list
    val playlists by viewModel.playlists.collectAsState()

    // Checked items, one set per tab
    var selectedSongs by remember { mutableStateOf(emptySet<Long>()) }
    var selectedPlaylists by remember { mutableStateOf(emptySet<Long>()) }
    var selectedFavorites by remember { mutableStateOf(emptySet<Long>()) }

    // IDs of every item in the open tab
    val tabIds: Set<Long> = when (selectedTab) {
        0 -> songs.orEmpty().map { it.id }
        1 -> playlists.orEmpty().map { it.id }
        else -> songs.orEmpty().filter { it.favorite }.map { it.id }
    }.toSet()
    // IDs checked in the open tab (only ones that still exist)
    val tabSelected: Set<Long> = when (selectedTab) {
        0 -> selectedSongs
        1 -> selectedPlaylists
        else -> selectedFavorites
    } intersect tabIds

    // Stacks items vertically, fills screen
    Column(modifier = Modifier.fillMaxSize()) {
        // Top bar: title, menu, select all
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Page title (bold, large), takes leftover space
            Text(
                t("Library"),
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold,
                modifier = Modifier
                    .weight(1f)
                    .padding(16.dp)
            )
            // If anything is checked, show three dot menu for it
            if (tabSelected.isNotEmpty()) {
                SelectionMenu(
                    selectedTab = selectedTab,
                    selectedSongs = songs.orEmpty().filter { it.id in tabSelected },
                    selectedPlaylists = playlists.orEmpty().filter { it.id in tabSelected },
                    viewModel = viewModel
                )
            }
            // Select all box (top right), space on right
            Box(modifier = Modifier.padding(end = 8.dp)) {
                SelectAllCheckbox(
                    selectedCount = tabSelected.size,
                    totalCount = tabIds.size,
                    onToggle = {
                        // If all checked, uncheck all. Otherwise check all.
                        val allChecked = tabIds.isNotEmpty() && tabSelected.size == tabIds.size
                        val newSelection = if (allChecked) emptySet() else tabIds
                        // Save to the open tab's set
                        when (selectedTab) {
                            0 -> selectedSongs = newSelection
                            1 -> selectedPlaylists = newSelection
                            else -> selectedFavorites = newSelection
                        }
                    }
                )
            }
        }

        // Tab bar (colors from Theme.kt)
        TabRow(selectedTabIndex = selectedTab) {
            // Loop through each tab
            tabs.forEachIndexed { index, name ->
                // One tab: highlight if open, tap to open
                Tab(
                    selected = selectedTab == index,
                    onClick = { selectedTab = index },
                    text = { Text(t(name)) }
                )
            }
        }

        // Show the open tab's content
        when (selectedTab) {
            0 -> SongsTab(viewModel, navController, false, selectedSongs) { selectedSongs = it }
            1 -> PlaylistsTab(viewModel, navController, selectedPlaylists) { selectedPlaylists = it }
            else -> SongsTab(viewModel, navController, true, selectedFavorites) { selectedFavorites = it }
        }
    }
}

@Composable
// Select all box: checked = all, dash = some, empty = none
fun SelectAllCheckbox(selectedCount: Int, totalCount: Int, onToggle: () -> Unit) {
    // Pick box look from how many are checked
    val state = when {
        totalCount > 0 && selectedCount == totalCount -> ToggleableState.On
        selectedCount > 0 -> ToggleableState.Indeterminate
        else -> ToggleableState.Off
    }
    // Three-state checkbox
    TriStateCheckbox(state = state, onClick = onToggle)
}

@Composable
// Three dot menu for all checked items in the open tab
// Songs/Favorites: Delete All, Add All To, Favorite/Unfavorite All
// Playlists: Delete All
// onRemoveAll: only given on Playlist Screen, adds "Remove All" option first
fun SelectionMenu(
    selectedTab: Int,
    selectedSongs: List<Song>,
    selectedPlaylists: List<Playlist>,
    viewModel: MusicViewModel,
    onRemoveAll: (() -> Unit)? = null
) {
    // Gets playlist list
    val playlists by viewModel.playlists.collectAsState()
    // Is menu open
    var expanded by remember { mutableStateOf(false) }
    // Is menu showing playlist picker
    var showPlaylists by remember { mutableStateOf(false) }
    // Is delete popup open
    var showDelete by remember { mutableStateOf(false) }
    // Is "new playlist" popup open
    var showCreatePlaylist by remember { mutableStateOf(false) }
    // True if on Playlists tab
    val isPlaylistTab = selectedTab == 1
    // True if every checked song is a favorite
    val allFavorited = selectedSongs.isNotEmpty() && selectedSongs.all { it.favorite }

    // Holds button and its menu
    Box {
        // Three dot button: opens main menu
        IconButton(onClick = {
            showPlaylists = false
            expanded = true
        }) {
            Icon(Icons.Filled.MoreVert, contentDescription = "More")
        }

        // Pop-up menu
        DropdownMenu(
            expanded = expanded,
            // Tap outside: close and reset
            onDismissRequest = {
                expanded = false
                showPlaylists = false
            }
        ) {
            // Playlist picker page
            if (showPlaylists) {
                // Back arrow: return to main menu
                IconButton(onClick = { showPlaylists = false }) {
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
                // One item per playlist: adds all checked songs to it
                list.forEach { playlist ->
                    DropdownMenuItem(
                        text = { Text(playlist.name) },
                        // Playlist cover (music icon if none)
                        leadingIcon = { SongCover(playlist.coverUri, 32.dp, Icons.Filled.LibraryMusic) },
                        onClick = {
                            selectedSongs.forEach { viewModel.addToPlaylist(playlist.id, it.id) }
                            expanded = false
                            showPlaylists = false
                        }
                    )
                }
                // "+ Playlist": opens "new playlist" popup
                DropdownMenuItem(
                    text = { Text(t("Playlist")) },
                    leadingIcon = { Icon(Icons.Filled.Add, null) },
                    onClick = {
                        expanded = false
                        showPlaylists = false
                        showCreatePlaylist = true
                    }
                )

            // Main menu page
            } else {
                // Remove All: takes checked songs out of this playlist (Playlist Screen only)
                if (onRemoveAll != null) {
                    DropdownMenuItem(
                        text = { Text(t("Remove All")) },
                        leadingIcon = { Icon(Icons.Filled.Remove, null) },
                        onClick = {
                            expanded = false
                            onRemoveAll()
                        }
                    )
                }
                // Delete All: opens delete popup
                DropdownMenuItem(
                    text = { Text(t("Delete All")) },
                    leadingIcon = { Icon(Icons.Filled.Delete, null) },
                    onClick = {
                        expanded = false
                        showDelete = true
                    }
                )
                // Song options (not on Playlists tab)
                if (!isPlaylistTab) {
                    // Add All To: switches to playlist picker
                    DropdownMenuItem(
                        text = { Text(t("Add All To")) },
                        leadingIcon = { Icon(Icons.Filled.Add, null) },
                        onClick = { showPlaylists = true }
                    )
                    // Favorite/Unfavorite All: flips every checked song
                    DropdownMenuItem(
                        text = { Text(t(if (allFavorited) "Unfavorite All" else "Favorite All")) },
                        leadingIcon = {
                            if (allFavorited) UnfavoriteIcon() else Icon(Icons.Filled.FavoriteBorder, null)
                        },
                        onClick = {
                            expanded = false
                            selectedSongs.forEach { viewModel.updateSong(it.copy(favorite = !allFavorited)) }
                        }
                    )
                }
            }
        }
    }

    // If delete popup is open
    if (showDelete) {
        // Ask before deleting (text depends on tab)
        ConfirmDialog(
            title = if (isPlaylistTab) "Delete selected playlists?" else "Delete selected songs?",
            message = if (isPlaylistTab) {
                t("All %s selected playlist(s) will be deleted. Your songs will stay in the library.", selectedPlaylists.size)
            } else {
                t("All %s selected song(s) will be removed from your library and playlists. The files on your device will not be deleted.", selectedSongs.size)
            },
            // Yes: delete checked items, close popup
            onConfirm = {
                if (isPlaylistTab) {
                    selectedPlaylists.forEach { viewModel.deletePlaylist(it) }
                } else {
                    selectedSongs.forEach { viewModel.deleteSong(it) }
                }
                showDelete = false
            },
            // No: close popup
            onDismiss = { showDelete = false }
        )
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

@Composable
// Heart icon with a slash (used for "Unfavorite")
fun UnfavoriteIcon() {
    // Current icon color
    val color = LocalContentColor.current
    // Empty heart icon
    Icon(
        Icons.Filled.FavoriteBorder,
        contentDescription = null,
        // Draw heart, then a slash on top
        modifier = Modifier.drawWithContent {
            drawContent()
            // Diagonal line from top left to bottom right
            drawLine(
                color = color,
                start = Offset(size.width * 0.12f, size.height * 0.12f),
                end = Offset(size.width * 0.88f, size.height * 0.88f),
                // Slash thickness, rounded ends
                strokeWidth = 2.dp.toPx(),
                cap = StrokeCap.Round
            )
        }
    )
}

@Composable
// Sort button with a drop-down list of options
fun SortButton(label: String, options: Map<String, String>, onPick: (String) -> Unit) {
    // Is sort menu open
    var showSortMenu by remember { mutableStateOf(false) }

    // Holds button and its menu
    Box {
        // Text-only button: sort icon + current sort name
        TextButton(onClick = { showSortMenu = true }) {
            Icon(Icons.AutoMirrored.Filled.Sort, contentDescription = null)
            // Horizontal gap
            Spacer(Modifier.width(4.dp))
            Text(t(label))
        }
        // Pop-up list of sort options
        DropdownMenu(expanded = showSortMenu, onDismissRequest = { showSortMenu = false }) {
            // One item per option: picks it, closes menu
            options.forEach { (key, name) ->
                DropdownMenuItem(
                    text = { Text(t(name)) },
                    onClick = {
                        onPick(key)
                        showSortMenu = false
                    }
                )
            }
        }
    }
}

@Composable
// Three dot menu for one song: Edit, (Remove), Delete, Add To, Favorite/Unfavorite
// onRemove: only given on Playlist Screen, adds "Remove" option
fun LibrarySongMenu(song: Song, viewModel: MusicViewModel, navController: NavController, onRemove: (() -> Unit)? = null) {
    // Is menu open
    var expanded by remember { mutableStateOf(false) }
    // Is menu showing playlist picker
    var showPlaylists by remember { mutableStateOf(false) }
    // Is "new playlist" popup open
    var showCreatePlaylist by remember { mutableStateOf(false) }
    // Is delete popup open
    var showDelete by remember { mutableStateOf(false) }

    // Holds button and its menu
    Box {
        // Three dot button: opens main menu
        IconButton(onClick = {
            showPlaylists = false
            expanded = true
        }) {
            Icon(Icons.Filled.MoreVert, contentDescription = "More")
        }
        // Pop-up menu
        DropdownMenu(
            expanded = expanded,
            // Tap outside: close and reset
            onDismissRequest = {
                expanded = false
                showPlaylists = false
            }
        ) {
            // Playlist picker page: Back, playlists, + Playlist
            if (showPlaylists) {
                PlaylistPickerItems(
                    viewModel = viewModel,
                    onBack = { showPlaylists = false },
                    // Pick a playlist: add song, close menu
                    onPick = { playlist ->
                        viewModel.addToPlaylist(playlist.id, song.id)
                        expanded = false
                        showPlaylists = false
                    },
                    // "+ Playlist": close menu, open popup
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
                // Remove: takes song out of this playlist (Playlist Screen only)
                if (onRemove != null) {
                    DropdownMenuItem(
                        text = { Text(t("Remove")) },
                        leadingIcon = { Icon(Icons.Filled.Remove, null) },
                        onClick = {
                            expanded = false
                            onRemove()
                        }
                    )
                }
                // Delete: opens delete popup
                DropdownMenuItem(
                    text = { Text(t("Delete")) },
                    leadingIcon = { Icon(Icons.Filled.Delete, null) },
                    onClick = {
                        expanded = false
                        showDelete = true
                    }
                )
                // Add To: switches to playlist picker
                DropdownMenuItem(
                    text = { Text(t("Add To")) },
                    leadingIcon = { Icon(Icons.Filled.Add, null) },
                    onClick = { showPlaylists = true }
                )
                // Favorite/Unfavorite: flips favorite
                DropdownMenuItem(
                    text = { Text(t(if (song.favorite) "Unfavorite" else "Favorite")) },
                    leadingIcon = {
                        if (song.favorite) UnfavoriteIcon() else Icon(Icons.Filled.FavoriteBorder, null)
                    },
                    onClick = {
                        expanded = false
                        viewModel.toggleFavorite(song)
                    }
                )
            }
        }
    }

    // If "new playlist" popup is open
    if (showCreatePlaylist) {
        AddPlaylistDialog(viewModel) { showCreatePlaylist = false }
    }

    // If delete popup is open
    if (showDelete) {
        // Ask before deleting song
        ConfirmDialog(
            title = "Delete song?",
            message = t("\"%s\" will be removed from your library and playlists. The file on your phone is not deleted.", song.title),
            onConfirm = {
                viewModel.deleteSong(song)
                showDelete = false
            },
            onDismiss = { showDelete = false }
        )
    }
}

@Composable
// Three dot menu for one playlist: Edit, Delete
fun PlaylistMenu(playlist: Playlist, viewModel: MusicViewModel) {
    // Is menu open
    var expanded by remember { mutableStateOf(false) }
    // Is edit popup open
    var showEdit by remember { mutableStateOf(false) }
    // Is delete popup open
    var showDelete by remember { mutableStateOf(false) }

    // Holds button and its menu
    Box {
        // Three dot button: opens menu
        IconButton(onClick = { expanded = true }) {
            Icon(Icons.Filled.MoreVert, contentDescription = "More")
        }
        // Pop-up menu
        DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
            // Edit: opens edit popup
            DropdownMenuItem(
                text = { Text(t("Edit")) },
                leadingIcon = { Icon(Icons.Filled.Edit, null) },
                onClick = {
                    expanded = false
                    showEdit = true
                }
            )
            // Delete: opens delete popup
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

    // If edit popup is open
    if (showEdit) {
        // Edit name/description, save trimmed text
        PlaylistDialog(
            title = "Edit Playlist",
            startName = playlist.name,
            startDescription = playlist.description,
            onSave = { name, description ->
                viewModel.updatePlaylist(playlist.copy(name = name.trim(), description = description.trim()))
                showEdit = false
            },
            onDismiss = { showEdit = false }
        )
    }

    // If delete popup is open
    if (showDelete) {
        // Ask before deleting playlist
        ConfirmDialog(
            title = "Delete Playlist?",
            message = t("\"%s\" will be deleted. Your songs will stay in the library.", playlist.name),
            onConfirm = {
                viewModel.deletePlaylist(playlist)
                showDelete = false
            },
            onDismiss = { showDelete = false }
        )
    }
}

@Composable
// Songs tab (also Favorites tab when onlyFavorites = true)
fun SongsTab(
    viewModel: MusicViewModel,
    navController: NavController,
    onlyFavorites: Boolean,
    selectedIds: Set<Long>,
    onSelectionChange: (Set<Long>) -> Unit
) {
    // Gets song list
    val songs by viewModel.songs.collectAsState()
    // Gets saved settings (sort order)
    val settings by viewModel.settings.collectAsState()
    // Gets player status
    val playerState by viewModel.playerState.collectAsState()

    // If songs not loaded yet, show spinner and stop
    val allSongs = songs
    if (allSongs == null) {
        LoadingState()
        return
    }

    // Keep only favorites if needed, then sort
    val filtered = if (onlyFavorites) allSongs.filter { it.favorite } else allSongs
    val sorted = sortSongs(filtered, settings.sortOrder)

    // If list is empty, show message and stop
    if (sorted.isEmpty()) {
        if (onlyFavorites) {
            EmptyState("No favorites yet.", icon = Icons.Filled.Favorite)
        } else {
            // Button goes to Create Screen
            EmptyState("No songs yet.", "Upload Music") {
                // Open Create like a tab, so tapping Library again returns here
                navController.navigate(Screen.Create.route) {
                    popUpTo(navController.graph.findStartDestination().id) {
                        saveState = true
                    }
                    launchSingleTop = true
                    restoreState = true
                }
            }
        }
        return
    }

    // Checked songs that are in this list
    val selected = selectedIds intersect sorted.map { it.id }.toSet()
    // Row icon: heart for Favorites, note for Songs
    val rowIcon = if (onlyFavorites) Icons.Filled.Favorite else Icons.Filled.MusicNote

    // Stacks items vertically, fills screen
    Column(modifier = Modifier.fillMaxSize()) {
        // Header row: count + sort button, space on sides
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Song count, takes leftover space
            Text(
                if (onlyFavorites) t("%s Favorited", sorted.size) else t("%s Songs", sorted.size),
                modifier = Modifier.weight(1f)
            )
            // Sort button: saves picked order
            SortButton(
                label = sortNames[settings.sortOrder] ?: "Sort",
                options = sortNames,
                onPick = { viewModel.setSortOrder(it) }
            )
        }

        // Scrollable song list, space on sides
        LazyColumn(modifier = Modifier.padding(horizontal = 16.dp)) {
            // One row per song
            itemsIndexed(sorted, key = { _, song -> song.id }) { index, song ->
                // Song row: highlight if playing, tap to play list from here
                SongRow(
                    song = song,
                    isCurrent = song.id == playerState.currentSongId,
                    icon = rowIcon,
                    onClick = { viewModel.playSongs(sorted, index) }
                ) {
                    // Right side: checkbox + menu
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        // Checkbox: add/remove song from checked set
                        Checkbox(
                            checked = song.id in selected,
                            onCheckedChange = { checked ->
                                onSelectionChange(if (checked) selectedIds + song.id else selectedIds - song.id)
                            }
                        )
                        // Three dot menu for this song
                        LibrarySongMenu(song, viewModel, navController)
                    }
                }
            }
        }
    }
}

@Composable
// Playlists tab
fun PlaylistsTab(
    viewModel: MusicViewModel,
    navController: NavController,
    selectedIds: Set<Long>,
    onSelectionChange: (Set<Long>) -> Unit
) {
    // Gets playlist list
    val playlists by viewModel.playlists.collectAsState()
    // Gets saved settings (sort order)
    val settings by viewModel.settings.collectAsState()
    // Is "new playlist" popup open
    var showCreate by remember { mutableStateOf(false) }
    // App context (needed for file access)
    val context = LocalContext.current

    // What to do with the picked cover image
    var onCoverPicked by remember { mutableStateOf<((String) -> Unit)?>(null) }
    // Opens phone image picker
    val coverPicker = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        // If an image was picked
        if (uri != null) {
            // Keep access to the image after app restarts
            try {
                context.contentResolver.takePersistableUriPermission(uri, Intent.FLAG_GRANT_READ_URI_PERMISSION)
            } catch (_: SecurityException) {
            }
            // Save the image as the cover
            onCoverPicked?.invoke(uri.toString())
        }
        // Clear waiting action
        onCoverPicked = null
    }

    // If playlists not loaded yet, show spinner and stop
    val unsorted = playlists
    if (unsorted == null) {
        LoadingState()
        return
    }

    // Sort names, but "Artist" shows as "Description"
    val playlistSortNames = sortNames + ("artist" to "Description")

    // Sort playlists ("artist" sorts by description)
    val list = when (settings.sortOrder) {
        "title" -> unsorted.sortedBy { it.name.lowercase() }
        "artist" -> unsorted.sortedBy { it.description.lowercase() }
        "date" -> unsorted.sortedByDescending { it.dateCreated }
        else -> unsorted
    }

    // Checked playlists that are in this list
    val selected = selectedIds intersect list.map { it.id }.toSet()

    // Stacks items vertically, fills screen
    Column(modifier = Modifier.fillMaxSize()) {
        // Header row: add button + sort button, space on sides
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Filled button: opens "new playlist" popup
            Button(
                onClick = { showCreate = true },
                modifier = Modifier.padding(vertical = 16.dp)
            ) {
                Icon(Icons.Filled.Add, contentDescription = null)
                // Horizontal gap
                Spacer(Modifier.width(4.dp))
                Text(t("Playlist"))
            }
            // Push sort button to the right
            Spacer(Modifier.weight(1f))
            // Sort button (only if there are playlists): saves picked order
            if (list.isNotEmpty()) {
                SortButton(
                    label = playlistSortNames[settings.sortOrder] ?: "Sort",
                    options = playlistSortNames,
                    onPick = { viewModel.setSortOrder(it) }
                )
            }
        }

        // If no playlists, show message
        if (list.isEmpty()) {
            EmptyState("No playlists yet.", icon = Icons.AutoMirrored.Filled.LibraryBooks)
        } else {
            // Scrollable playlist list, space on sides
            LazyColumn(modifier = Modifier.padding(horizontal = 16.dp)) {
                // One row per playlist
                items(list, key = { it.id }) { playlist ->
                    // Row + divider line below
                    Column {
                        // Playlist row: tap to open Playlist Screen
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { navController.navigate("playlist/${playlist.id}") }
                                .padding(vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            // Cover: tap to pick a new image
                            Box(
                                modifier = Modifier.clickable {
                                    onCoverPicked = { uri -> viewModel.setPlaylistCover(playlist, uri) }
                                    coverPicker.launch(arrayOf("image/*"))
                                }
                            ) {
                                // Cover image (50dp)
                                SongCover(playlist.coverUri, 50.dp, Icons.Filled.LibraryMusic)
                            }
                            // Horizontal gap
                            Spacer(Modifier.width(16.dp))
                            // Name + description, takes leftover space
                            Column(modifier = Modifier.weight(1f)) {
                                // Playlist name (bold)
                                Text(playlist.name, fontWeight = FontWeight.Bold)
                                // Description (small), only if not blank
                                if (playlist.description.isNotBlank()) {
                                    Text(playlist.description, style = MaterialTheme.typography.bodySmall)
                                }
                            }
                            // Checkbox: add/remove playlist from checked set
                            Checkbox(
                                checked = playlist.id in selected,
                                onCheckedChange = { checked ->
                                    onSelectionChange(if (checked) selectedIds + playlist.id else selectedIds - playlist.id)
                                }
                            )
                            // Three dot menu for this playlist
                            PlaylistMenu(playlist, viewModel)
                        }
                        // Divider line
                        HorizontalDivider()
                    }
                }
            }
        }
    }

    // If "new playlist" popup is open
    if (showCreate) {
        // Empty form: save creates playlist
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
