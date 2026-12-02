// File Package name
package com.aradium.aradium

// Import basic tools
import android.content.Intent
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.LibraryBooks
import androidx.compose.material.icons.automirrored.filled.Sort
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.DragHandle
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Shuffle
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Checkbox
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.toMutableStateList
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathFillType
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.path
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.zIndex
import androidx.navigation.NavController
import coil.compose.AsyncImage
import kotlinx.coroutines.launch

// Picture frame icon: sharp square corners, mountains inside
private val SharpFrameImageIcon: ImageVector by lazy {
    // Icon size: 24 x 24
    ImageVector.Builder(
        name = "SharpFrameImage",
        defaultWidth = 24.dp,
        defaultHeight = 24.dp,
        viewportWidth = 24f,
        viewportHeight = 24f
    ).apply {
        // One shape, inner square cut out (EvenOdd)
        path(fill = SolidColor(Color.Black), pathFillType = PathFillType.EvenOdd) {
            // Outer edge of frame
            moveTo(3f, 3f)
            horizontalLineTo(21f)
            verticalLineTo(21f)
            horizontalLineTo(3f)
            close()
            // Inner edge of frame (makes it hollow)
            moveTo(5f, 5f)
            horizontalLineTo(19f)
            verticalLineTo(19f)
            horizontalLineTo(5f)
            close()
            // Mountains inside frame
            moveTo(14.14f, 11.86f)
            lineTo(11.14f, 15.73f)
            lineTo(9f, 13.14f)
            lineTo(6f, 17f)
            horizontalLineTo(18f)
            close()
        }
    }.build()
}

// Sort options: saved key to shown name (in menu order)
val playlistSortNames = mapOf(
    "custom" to "Custom",
    "date" to "Order Added",
    "title" to "Name A-Z",
    "artist" to "Artist"
)

@Composable
// Function for Playlist Screen
fun PlaylistScreen(viewModel: MusicViewModel, navController: NavController, playlistId: Long) {
    // Gets this playlist (made once per playlist)
    val playlistFlow = remember(playlistId) { viewModel.getPlaylist(playlistId) }
    // Gets this playlist's songs (made once per playlist)
    val songsFlow = remember(playlistId) { viewModel.getPlaylistSongs(playlistId) }
    // Playlist info (null while loading)
    val playlist by playlistFlow.collectAsState(initial = null)
    // Songs in saved order
    val songs by songsFlow.collectAsState(initial = emptyList())
    // Gets player status
    val playerState by viewModel.playerState.collectAsState()

    // Chosen sort (kept when screen rotates)
    var sortOrder by rememberSaveable { mutableStateOf("custom") }
    // Is sort menu open
    var showSortMenu by remember { mutableStateOf(false) }
    // Is edit playlist popup open
    var showEdit by remember { mutableStateOf(false) }
    // Is delete playlist popup open
    var showDelete by remember { mutableStateOf(false) }
    // Is add songs popup open
    var showAddSongs by remember { mutableStateOf(false) }
    // Checked songs in this playlist
    var selectedIds by remember { mutableStateOf(emptySet<Long>()) }

    // App context (needed for file access)
    val context = LocalContext.current
    // Opens phone image picker, saves picked image as cover
    val coverPicker = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        val target = playlist
        // If an image was picked and playlist is loaded
        if (uri != null && target != null) {
            // Keep access to the image after app restarts
            try {
                context.contentResolver.takePersistableUriPermission(uri, Intent.FLAG_GRANT_READ_URI_PERMISSION)
            } catch (_: SecurityException) {
            }
            // Save the image as the cover
            viewModel.setPlaylistCover(target, uri.toString())
        }
    }

    // If playlist not loaded yet, show spinner and stop
    val current = playlist
    if (current == null) {
        LoadingState()
        return
    }

    // Songs sorted by chosen sort
    val shownSongs = sortSongs(songs, sortOrder)

    // IDs of every song in this playlist
    val allIds = songs.map { it.id }.toSet()
    // IDs checked (only ones still in playlist)
    val selected = selectedIds intersect allIds

    // --- Drag and drop (Custom order only) ---
    // Song list scroll position
    val listState = rememberLazyListState()
    // Runs scroll fixes in background
    val scope = rememberCoroutineScope()
    // Rows can only be dragged in Custom order
    val canDrag = sortOrder == "custom"
    // Working copy of order while dragging (resets when saved order changes)
    val order = remember(songs) { songs.toMutableStateList() }
    // Latest saved song order
    val latestSongs by rememberUpdatedState(songs)
    // ID of song being dragged (null if none)
    var draggingId by remember { mutableStateOf<Long?>(null) }
    // How far dragged row is from its spot
    var dragOffset by remember { mutableFloatStateOf(0f) }
    // Songs shown in list
    val listSongs = if (canDrag) order else shownSongs

    // Moves dragged row with finger, swaps with row underneath
    fun dragBy(dy: Float) {
        // Stop if nothing is being dragged
        val id = draggingId ?: return
        // Move row by finger distance
        dragOffset += dy
        // Rows on screen right now
        val items = listState.layoutInfo.visibleItemsInfo
        // Dragged row (stop if off screen)
        val dragged = items.firstOrNull { it.key == id } ?: return
        // Middle of dragged row
        val middle = (dragged.offset + dragOffset + dragged.size / 2f).toInt()
        // Row under the middle (not the dragged one)
        val target = items.firstOrNull { it.key != id && middle in it.offset until it.offset + it.size }
        // If over another row, swap them
        if (target != null) {
            val from = order.indexOfFirst { it.id == id }
            val to = order.indexOfFirst { it.id == target.key }
            if (from >= 0 && to >= 0) {
                // Remember top row spot (keeps list from jumping)
                val firstIndex = listState.firstVisibleItemIndex
                val firstOffset = listState.firstVisibleItemScrollOffset
                // Swap rows, keep dragged row under finger
                order.add(to, order.removeAt(from))
                dragOffset += dragged.offset - target.offset
                // If top row moved, put scroll back
                if (from == firstIndex || to == firstIndex) {
                    scope.launch { listState.scrollToItem(firstIndex, firstOffset) }
                }
            }
        }
        // Dragged row's top and bottom edges
        val top = dragged.offset + dragOffset
        val bottom = top + dragged.size
        // List's visible top and bottom edges
        val viewStart = listState.layoutInfo.viewportStartOffset
        val viewEnd = listState.layoutInfo.viewportEndOffset
        // Auto-scroll speed near edges (max 20 per move)
        val scroll = when {
            bottom > viewEnd -> (bottom - viewEnd).coerceAtMost(20f)
            top < viewStart -> (top - viewStart).coerceAtLeast(-20f)
            else -> 0f
        }
        // Scroll list, keep dragged row under finger
        if (scroll != 0f) {
            dragOffset += listState.dispatchRawDelta(scroll)
        }
    }

    // On drop: save new order, stop dragging
    fun endDrag() {
        val id = draggingId
        if (id != null) {
            // Old spot and new spot of dragged song
            val from = latestSongs.indexOfFirst { it.id == id }
            val to = order.indexOfFirst { it.id == id }
            // If it moved, save new order
            if (from >= 0 && to >= 0 && from != to) {
                viewModel.moveSong(current.id, latestSongs, from, to)
            }
        }
        // Reset drag
        draggingId = null
        dragOffset = 0f
    }

    // Stacks items vertically
    Column(
        // Fill screen, add space around edges
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        // Artwork area, full width, centered, space below
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 12.dp),
            contentAlignment = Alignment.Center
        ) {
            // Grey square: tap anywhere to pick new cover
            Box(
                modifier = Modifier
                    .size(220.dp)
                    .background(MaterialTheme.colorScheme.surfaceVariant)
                    .clickable { coverPicker.launch(arrayOf("image/*")) },
                contentAlignment = Alignment.Center
            ) {
                // If playlist has a cover, show it filling the square
                if (current.coverUri != null) {
                    AsyncImage(
                        model = current.coverUri,
                        contentDescription = "Playlist artwork",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                } else {
                    // No cover: faded frame icon in center
                    Icon(
                        SharpFrameImageIcon,
                        contentDescription = "Add cover",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f),
                        modifier = Modifier.size(52.dp)
                    )
                }
            }
        }

        // Title row: back, name, edit, delete
        Row(verticalAlignment = Alignment.CenterVertically) {
            // Back button: returns to last page
            IconButton(onClick = { navController.popBackStack() }) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
            }
            // Playlist name (large, bold), takes leftover space
            Text(
                current.name,
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.weight(1f)
            )
            // Edit button: opens edit popup
            IconButton(onClick = { showEdit = true }) {
                Icon(Icons.Filled.Edit, contentDescription = "Edit Playlist")
            }
            // Delete button: opens delete popup
            IconButton(onClick = { showDelete = true }) {
                Icon(Icons.Filled.Delete, contentDescription = "Delete Playlist")
            }
        }

        // Description (only if it has one)
        if (current.description.isNotBlank()) {
            Text(current.description, modifier = Modifier.padding(start = 12.dp))
        }
        // Song count (small)
        Text(
            t("%s songs", songs.size),
            style = MaterialTheme.typography.bodySmall,
            modifier = Modifier.padding(start = 12.dp)
        )

        // Button row: Play, Shuffle, Add ... menu, select all
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Filled button: play songs in shown order (off if empty)
            Button(onClick = { viewModel.playSongs(shownSongs) }, enabled = songs.isNotEmpty()) {
                Icon(Icons.Filled.PlayArrow, contentDescription = null)
                Text(t("Play"))
            }
            // Horizontal gap
            Spacer(Modifier.width(8.dp))
            // Outlined button: shuffle play (off if empty)
            OutlinedButton(onClick = { viewModel.shuffleSongs(songs) }, enabled = songs.isNotEmpty()) {
                Icon(Icons.Filled.Shuffle, contentDescription = null)
            }
            // Horizontal gap
            Spacer(Modifier.width(8.dp))
            // Outlined button: opens add songs popup
            OutlinedButton(onClick = { showAddSongs = true }) {
                Icon(Icons.Filled.Add, contentDescription = null)
                Text(t("Add"))
            }
            // Push menu + select all box to the far right
            Spacer(Modifier.weight(1f))
            // If anything is checked, show three dot menu for it
            if (selected.isNotEmpty()) {
                SelectionMenu(
                    selectedTab = 0,
                    selectedSongs = songs.filter { it.id in selected },
                    selectedPlaylists = emptyList(),
                    viewModel = viewModel,
                    // Remove All: take checked songs out, clear checks
                    onRemoveAll = {
                        selected.forEach { viewModel.removeFromPlaylist(current.id, it) }
                        selectedIds = emptySet()
                    }
                )
            }
            // Select all box: if all checked, uncheck all. Otherwise check all.
            SelectAllCheckbox(
                selectedCount = selected.size,
                totalCount = allIds.size,
                onToggle = {
                    val allChecked = allIds.isNotEmpty() && selected.size == allIds.size
                    selectedIds = if (allChecked) emptySet() else allIds
                }
            )
        }

        // Sort row, pushed to the right side
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
            // Holds sort button and its menu
            Box {
                // Text-only button: shows current sort, opens menu
                TextButton(onClick = { showSortMenu = true }) {
                    Icon(Icons.AutoMirrored.Filled.Sort, contentDescription = null)
                    // Horizontal gap
                    Spacer(Modifier.width(4.dp))
                    Text(t(playlistSortNames[sortOrder] ?: "Sort"))
                }
                // Pop-up sort menu
                DropdownMenu(expanded = showSortMenu, onDismissRequest = { showSortMenu = false }) {
                    // One item per sort: pick it, close menu
                    playlistSortNames.forEach { (key, name) ->
                        DropdownMenuItem(
                            text = { Text(t(name)) },
                            onClick = {
                                sortOrder = key
                                showSortMenu = false
                            }
                        )
                    }
                }
            }
        }

        // If no songs, show message + Add Songs button
        if (songs.isEmpty()) {
            EmptyState("Playlist is empty.", "Add Songs", icon = Icons.AutoMirrored.Filled.LibraryBooks, iconSize = 48.dp) { showAddSongs = true }
        } else {
            // Scrollable song list
            LazyColumn(state = listState) {
                // One row per song
                itemsIndexed(listSongs, key = { _, song -> song.id }) { index, song ->
                    // True if this row is being dragged
                    val isDragging = song.id == draggingId
                    // Dragged row: on top, follows finger, highlighted. Other rows: slide smoothly
                    Box(
                        modifier = if (isDragging) {
                            Modifier
                                .zIndex(1f)
                                .graphicsLayer { translationY = dragOffset }
                                .background(MaterialTheme.colorScheme.surfaceVariant)
                        } else {
                            Modifier.animateItem()
                        }
                    ) {
                        // Song row: highlight if playing, tap to play list from here
                        SongRow(
                            song = song,
                            isCurrent = song.id == playerState.currentSongId,
                            onClick = { viewModel.playSongs(listSongs, index) }
                        ) {
                            // Checkbox: add/remove song from checked set
                            Checkbox(
                                checked = song.id in selected,
                                onCheckedChange = { checked ->
                                    selectedIds = if (checked) selectedIds + song.id else selectedIds - song.id
                                }
                            )
                            // Drag handle (Custom order only): hold and drag to move song
                            if (canDrag) {
                                Icon(
                                    Icons.Filled.DragHandle,
                                    contentDescription = "Drag to reorder",
                                    modifier = Modifier
                                        // Touch area around handle
                                        .padding(12.dp)
                                        // Up/down drag: start, move, drop
                                        .pointerInput(song.id, order) {
                                            detectVerticalDragGestures(
                                                onDragStart = {
                                                    draggingId = song.id
                                                    dragOffset = 0f
                                                },
                                                onDragEnd = { endDrag() },
                                                onDragCancel = { endDrag() },
                                                onVerticalDrag = { change, dy ->
                                                    change.consume()
                                                    dragBy(dy)
                                                }
                                            )
                                        }
                                )
                            }
                            // Three dot menu: Edit, Remove, Delete, Add To, Favorite/Unfavorite
                            LibrarySongMenu(
                                song = song,
                                viewModel = viewModel,
                                navController = navController,
                                onRemove = { viewModel.removeFromPlaylist(current.id, song.id) }
                            )
                        }
                    }
                }
            }
        }
    }

    // If edit popup is open
    if (showEdit) {
        // Form filled with current info: save updates playlist
        PlaylistDialog(
            title = "Edit Playlist",
            startName = current.name,
            startDescription = current.description,
            onSave = { name, description ->
                viewModel.updatePlaylist(current.copy(name = name.trim(), description = description.trim()))
                showEdit = false
            },
            onDismiss = { showEdit = false }
        )
    }

    // If delete popup is open
    if (showDelete) {
        // Ask before deleting: yes deletes playlist and goes back
        ConfirmDialog(
            title = "Delete Playlist?",
            message = t("\"%s\" will be deleted. Your songs will stay in the library.", current.name),
            onConfirm = {
                showDelete = false
                viewModel.deletePlaylist(current)
                navController.popBackStack()
            },
            onDismiss = { showDelete = false }
        )
    }

    // If add songs popup is open
    if (showAddSongs) {
        AddSongsDialog(viewModel, current.id, songs) { showAddSongs = false }
    }
}

@Composable
// Popup: pick library songs to add to this playlist
fun AddSongsDialog(viewModel: MusicViewModel, playlistId: Long, playlistSongs: List<Song>, onDismiss: () -> Unit) {
    // Gets song list
    val allSongs by viewModel.songs.collectAsState()
    // IDs already in playlist
    val ids = playlistSongs.map { it.id }
    // Songs not in playlist yet
    val available = (allSongs ?: emptyList()).filter { it.id !in ids }

    // Popup window
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(t("Add songs")) },
        text = {
            // If nothing left to add, show message
            if (available.isEmpty()) {
                Text(t("No more songs to add."))
            } else {
                // Scrollable list of songs
                LazyColumn {
                    // One row per song
                    items(available, key = { it.id }) { song ->
                        // Row: tap to add song to playlist
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { viewModel.addToPlaylist(playlistId, song.id) }
                                .padding(vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            // Small cover
                            SongCover(song.coverUri, 40.dp)
                            // Horizontal gap
                            Spacer(Modifier.width(8.dp))
                            // Title + artist, takes leftover space
                            Column(modifier = Modifier.weight(1f)) {
                                Text(song.title, maxLines = 1)
                                Text(song.artist, style = MaterialTheme.typography.bodySmall, maxLines = 1)
                            }
                            // Plus icon
                            Icon(Icons.Filled.Add, contentDescription = "Add")
                        }
                    }
                }
            }
        },
        // Text-only button: closes popup
        confirmButton = {
            TextButton(onClick = onDismiss) { Text(t("Done")) }
        }
    )
}