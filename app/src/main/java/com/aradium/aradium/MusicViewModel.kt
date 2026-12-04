// File Package name
package com.aradium.aradium

// Import basic tools
import android.app.Application
import android.app.UiModeManager
import android.net.Uri
import android.os.Build
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import androidx.media3.common.AudioAttributes
import androidx.media3.common.C
import androidx.media3.common.MediaItem
import androidx.media3.common.Player
import androidx.media3.exoplayer.ExoPlayer
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

// Player status shown on screen
data class PlayerState(
    // Playing song ID (null if none)
    val currentSongId: Long? = null,
    // Playing or paused
    val isPlaying: Boolean = false,
    // Time into song (milliseconds)
    val position: Long = 0,
    // Song length (milliseconds)
    val duration: Long = 0,
    // Shuffle on or off
    val shuffle: Boolean = false,
    // Repeat off, all, or one
    val repeatMode: Int = Player.REPEAT_MODE_OFF
)

// Upload status for Create screen
data class UploadState(
    // Adding songs right now
    val isLoading: Boolean = false,
    // Songs just added
    val uploaded: List<Song> = emptyList(),
    // Error message (null if none)
    val error: String? = null
)

// Online song lookup status for Edit screen
data class LookupState(
    // Searching right now
    val isLoading: Boolean = false,
    // Found song info (null if none)
    val result: SongInfo? = null,
    // Error message (null if none)
    val error: String? = null
)

// App brain: holds data for screens, controls music player
class MusicViewModel(application: Application) : AndroidViewModel(application) {

    // Saves and loads songs and playlists
    private val repository = MusicRepository(application)
    // Saves and loads settings
    private val settingsStore = SettingsStore(application)

    // All songs (null while loading)
    val songs: StateFlow<List<Song>?> = repository.allSongs
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    // All playlists (null while loading)
    val playlists: StateFlow<List<Playlist>?> = repository.allPlaylists
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    // Saved settings (defaults until loaded)
    val settings: StateFlow<Settings> = settingsStore.settings
        .stateIn(viewModelScope, SharingStarted.Eagerly, Settings())

    // Player status (changed here, read by screens)
    private val _playerState = MutableStateFlow(PlayerState())
    val playerState: StateFlow<PlayerState> = _playerState.asStateFlow()

    // Upload status (changed here, read by screens)
    private val _uploadState = MutableStateFlow(UploadState())
    val uploadState: StateFlow<UploadState> = _uploadState.asStateFlow()

    // Lookup status (changed here, read by screens)
    private val _lookupState = MutableStateFlow(LookupState())
    val lookupState: StateFlow<LookupState> = _lookupState.asStateFlow()

    // Music player (null until created)
    private var controller: ExoPlayer? = null

    // Runs once when created
    init {
        // Make the music player
        createPlayer()
        // Update player status every half second (moves progress bar)
        viewModelScope.launch {
            while (true) {
                updatePlayerState()
                delay(500)
            }
        }
        // Keep the app's light/dark mode in sync with the Dark mode setting,
        // so the start screen and loading screen match it next time the app opens
        viewModelScope.launch {
            settingsStore.settings.collect { applyNightMode(it.darkMode) }
        }
    }

    // Android 12+: tells the phone which mode this app uses (start screen colors follow it)
    private fun applyNightMode(dark: Boolean) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            val uiModeManager = getApplication<Application>().getSystemService(UiModeManager::class.java)
            uiModeManager?.setApplicationNightMode(
                if (dark) UiModeManager.MODE_NIGHT_YES else UiModeManager.MODE_NIGHT_NO
            )
        }
    }

    // Makes the music player
    private fun createPlayer() {
        val app = getApplication<Application>()
        // Tell phone this is music
        val audioAttributes = AudioAttributes.Builder()
            .setUsage(C.USAGE_MEDIA)
            .setContentType(C.AUDIO_CONTENT_TYPE_MUSIC)
            .build()
        // Build player
        val player = ExoPlayer.Builder(app)
            // Pause when other apps play sound
            .setAudioAttributes(audioAttributes, true)
            // Pause when headphones unplug
            .setHandleAudioBecomingNoisy(true)
            // Keep playing with screen off
            .setWakeMode(C.WAKE_MODE_LOCAL)
            .build()
        // Save player
        controller = player
        // Listen for player changes
        player.addListener(object : Player.Listener {
            // Anything changed: update status
            override fun onEvents(player: Player, events: Player.Events) {
                updatePlayerState()
            }

            // New song started: add to play count
            override fun onMediaItemTransition(mediaItem: MediaItem?, reason: Int) {
                val id = mediaItem?.mediaId?.toLongOrNull()
                if (id != null) {
                    viewModelScope.launch { repository.markPlayed(id) }
                }
            }
        })
        // Set starting status
        updatePlayerState()
    }

    // Copies player info into player status
    private fun updatePlayerState() {
        // No player: skip
        val player = controller ?: return
        _playerState.value = PlayerState(
            currentSongId = player.currentMediaItem?.mediaId?.toLongOrNull(),
            isPlaying = player.isPlaying,
            // Never below 0
            position = player.currentPosition.coerceAtLeast(0),
            duration = player.duration.coerceAtLeast(0),
            shuffle = player.shuffleModeEnabled,
            repeatMode = player.repeatMode
        )
    }

    // Gets one song by ID
    fun getSong(id: Long): Flow<Song?> = repository.getSong(id)
    // Gets one playlist by ID
    fun getPlaylist(id: Long): Flow<Playlist?> = repository.getPlaylist(id)
    // Gets songs in a playlist, in order
    fun getPlaylistSongs(id: Long): Flow<List<Song>> = repository.getPlaylistSongs(id)

    // ---------- Player controls ----------

    // Plays a list of songs, starting at one
    fun playSongs(list: List<Song>, startIndex: Int = 0) {
        // No player or no songs: skip
        val player = controller ?: return
        if (list.isEmpty()) return
        // Turn songs into player items
        val items = list.map { song ->
            MediaItem.Builder()
                .setMediaId(song.id.toString())
                .setUri(Uri.parse(song.uri))
                .build()
        }
        // Load songs, start at chosen song (kept in range), from beginning
        player.setMediaItems(items, startIndex.coerceIn(0, items.size - 1), 0)
        player.prepare()
        player.play()
    }

    // Plays songs in random order
    fun shuffleSongs(list: List<Song>) {
        if (list.isEmpty()) return
        // List is already mixed, so player shuffle off
        controller?.shuffleModeEnabled = false
        playSongs(list.shuffled())
    }

    // Play if paused, pause if playing
    fun togglePlay() {
        val player = controller ?: return
        if (player.isPlaying) player.pause() else player.play()
    }

    // Next song
    fun next() {
        controller?.seekToNext()
    }

    // Previous song (or restart current)
    fun previous() {
        controller?.seekToPrevious()
    }

    // Jump to a time in the song
    fun seekTo(position: Long) {
        controller?.seekTo(position)
        updatePlayerState()
    }

    // Shuffle on or off
    fun toggleShuffle() {
        val player = controller ?: return
        player.shuffleModeEnabled = !player.shuffleModeEnabled
    }

    // Repeat: off -> all -> one -> off
    fun changeRepeat() {
        val player = controller ?: return
        player.repeatMode = when (player.repeatMode) {
            Player.REPEAT_MODE_OFF -> Player.REPEAT_MODE_ALL
            Player.REPEAT_MODE_ALL -> Player.REPEAT_MODE_ONE
            else -> Player.REPEAT_MODE_OFF
        }
    }

    // ---------- Songs ----------

    // Adds chosen files as songs
    fun uploadSongs(uris: List<Uri>) {
        if (uris.isEmpty()) return
        viewModelScope.launch {
            // Show loading, clear old error
            _uploadState.value = _uploadState.value.copy(isLoading = true, error = null)
            // Songs added and failed count
            val added = mutableListOf<Song>()
            var failed = 0
            // Add each file (count failures)
            for (uri in uris) {
                try {
                    added.add(repository.importSong(uri))
                } catch (e: Exception) {
                    failed++
                }
            }
            // Done: new songs on top, error if any failed
            _uploadState.value = UploadState(
                isLoading = false,
                uploaded = added + _uploadState.value.uploaded,
                error = if (failed > 0) "$failed file(s) could not be added" else null
            )
        }
    }

    // Clears "Just Added" list
    fun clearUploads() {
        _uploadState.value = UploadState()
    }

    // Saves changes to a song
    fun updateSong(song: Song) {
        viewModelScope.launch { repository.updateSong(song) }
    }

    // Favorite on or off
    fun toggleFavorite(song: Song) {
        updateSong(song.copy(favorite = !song.favorite))
    }

    // Deletes a song
    fun deleteSong(song: Song) {
        viewModelScope.launch {
            // If it's playing: stop and clear player
            if (_playerState.value.currentSongId == song.id) {
                controller?.stop()
                controller?.clearMediaItems()
            }
            repository.deleteSong(song)
            // Remove from "Just Added" list
            _uploadState.value = _uploadState.value.copy(
                uploaded = _uploadState.value.uploaded.filter { it.id != song.id }
            )
        }
    }

    // Sets or removes a song cover
    fun setCover(song: Song, uri: Uri?) {
        viewModelScope.launch {
            // No image: remove cover
            if (uri == null) {
                repository.updateSong(song.copy(coverUri = null))
            // Image picked: save copy, use as cover
            } else {
                try {
                    val path = repository.saveCover(uri)
                    repository.updateSong(song.copy(coverUri = path))
                } catch (e: Exception) {
                    // Can't save image: keep old cover
                }
            }
        }
    }

    // Searches online for song info
    fun lookupSong(title: String, artist: String) {
        // No title: skip
        if (title.isBlank()) return
        viewModelScope.launch {
            // Show loading
            _lookupState.value = LookupState(isLoading = true)
            try {
                val info = repository.lookupSong(title, artist)
                // Show result, or "No results" message
                _lookupState.value = if (info == null) {
                    LookupState(error = "No results found")
                } else {
                    LookupState(result = info)
                }
            // No internet or server error
            } catch (e: Exception) {
                _lookupState.value = LookupState(error = "Could not connect. Check your internet.")
            }
        }
    }

    // Clears lookup result
    fun clearLookup() {
        _lookupState.value = LookupState()
    }

    // ---------- Playlists ----------

    // Makes a new playlist (extra spaces removed)
    fun createPlaylist(name: String, description: String) {
        viewModelScope.launch { repository.createPlaylist(name.trim(), description.trim()) }
    }

    // Saves changes to a playlist
    fun updatePlaylist(playlist: Playlist) {
        viewModelScope.launch { repository.updatePlaylist(playlist) }
    }

    // Sets or removes a playlist cover
    fun setPlaylistCover(playlist: Playlist, coverUri: String?) {
        viewModelScope.launch { repository.updatePlaylist(playlist.copy(coverUri = coverUri)) }
    }

    // Deletes a playlist
    fun deletePlaylist(playlist: Playlist) {
        viewModelScope.launch { repository.deletePlaylist(playlist) }
    }

    // Adds a song to a playlist
    fun addToPlaylist(playlistId: Long, songId: Long) {
        viewModelScope.launch { repository.addToPlaylist(playlistId, songId) }
    }

    // Removes a song from a playlist
    fun removeFromPlaylist(playlistId: Long, songId: Long) {
        viewModelScope.launch { repository.removeFromPlaylist(playlistId, songId) }
    }

    // Moves a song up or down in a playlist
    fun moveSong(playlistId: Long, songs: List<Song>, from: Int, to: Int) {
        // New spot out of range: skip
        if (to < 0 || to >= songs.size) return
        // Take song out, put in new spot
        val list = songs.toMutableList()
        val song = list.removeAt(from)
        list.add(to, song)
        // Save new order
        viewModelScope.launch { repository.savePlaylistOrder(playlistId, list) }
    }

    // ---------- Settings ----------

    // Saves user name (extra spaces removed)
    fun setUserName(name: String) {
        viewModelScope.launch { settingsStore.setUserName(name.trim()) }
    }

    // Saves dark mode on or off
    fun setDarkMode(dark: Boolean) {
        viewModelScope.launch { settingsStore.setDarkMode(dark) }
    }

    // Saves song sort order
    fun setSortOrder(order: String) {
        viewModelScope.launch { settingsStore.setSortOrder(order) }
    }

    // Storage used by songs, artwork, and app data
    suspend fun calculateStorage(songs: List<Song>, playlists: List<Playlist>): StorageInfo =
        repository.calculateStorage(songs, playlists)

    // Saves app language
    fun setLanguage(code: String) {
        viewModelScope.launch { settingsStore.setLanguage(code) }
    }

    // Clears play history
    fun clearHistory() {
        viewModelScope.launch { repository.clearHistory() }
    }

    // App closing: shut down music player
    override fun onCleared() {
        controller?.release()
        controller = null
        super.onCleared()
    }
}
