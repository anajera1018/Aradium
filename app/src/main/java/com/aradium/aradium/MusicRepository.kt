// File Package name
package com.aradium.aradium

// Import basic tools
import android.content.Context
import android.content.Intent
import android.media.MediaMetadataRetriever
import android.net.Uri
import android.provider.OpenableColumns
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.withContext
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

// Storage used, in bytes: songs, artwork, everything else
data class StorageInfo(val songs: Long, val artwork: Long, val other: Long) {
    // All three added together
    val total: Long get() = songs + artwork + other
}

// Bytes split into number + unit in current language (e.g. "12.3", "Mb")
fun sizeParts(bytes: Long): Pair<String, String> {
    // Size units, smallest to biggest
    val units = listOf("B", "Kb", "Mb", "Gb")
    // Size in current unit
    var size = bytes.toDouble()
    // Which unit we're on (0 = B)
    var unit = 0
    // Keep dividing by 1024 until small enough (stop at Gb)
    while (size >= 1024 && unit < units.size - 1) {
        size /= 1024
        unit++
    }
    // Bytes as whole number, bigger units with 1 decimal (e.g. "12.3")
    val number = if (unit == 0) bytes.toString() else String.format(Locale.US, "%.1f", size)
    // Return number and translated unit
    return number to t(units[unit])
}

// Bytes as easy-to-read size (e.g. "12.3 Mb")
fun formatSize(bytes: Long): String {
    // Split into number and unit
    val (number, unit) = sizeParts(bytes)
    // Join with a space
    return "$number $unit"
}

// Middleman between app and data: database, files, and online lookup
class MusicRepository(private val context: Context) {

    // Database commands (MusicDao.kt)
    private val dao = MusicDatabase.getDatabase(context).musicDao()
    // Online song lookup (SongApi.kt)
    private val api = RetrofitInstance.api

    // All songs (updates live)
    val allSongs: Flow<List<Song>> = dao.getAllSongs()
    // All playlists (updates live)
    val allPlaylists: Flow<List<Playlist>> = dao.getAllPlaylists()

    // Gets one song by ID
    fun getSong(id: Long): Flow<Song?> = dao.getSong(id)
    // Gets one playlist by ID
    fun getPlaylist(id: Long): Flow<Playlist?> = dao.getPlaylist(id)
    // Gets songs in a playlist, in order
    fun getPlaylistSongs(id: Long): Flow<List<Song>> = dao.getPlaylistSongs(id)

    // Saves changes to a song
    suspend fun updateSong(song: Song) = dao.updateSong(song)

    // Deletes a song (removes it from playlists first)
    suspend fun deleteSong(song: Song) {
        dao.removeSongFromAllPlaylists(song.id)
        dao.deleteSong(song)
    }

    // Song was played: add 1 to play count, save time now
    suspend fun markPlayed(id: Long) = dao.markPlayed(id, System.currentTimeMillis())

    // Clears play history for all songs
    suspend fun clearHistory() = dao.clearHistory()

    // Makes a new playlist, returns its ID
    suspend fun createPlaylist(name: String, description: String): Long {
        return dao.insertPlaylist(Playlist(name = name, description = description))
    }

    // Saves changes to a playlist
    suspend fun updatePlaylist(playlist: Playlist) = dao.updatePlaylist(playlist)

    // Deletes a playlist (removes its songs list first, songs stay in library)
    suspend fun deletePlaylist(playlist: Playlist) {
        dao.clearPlaylist(playlist.id)
        dao.deletePlaylist(playlist)
    }

    // Adds a song to the end of a playlist
    suspend fun addToPlaylist(playlistId: Long, songId: Long) {
        // Current number of songs = next spot
        val count = dao.countPlaylistSongs(playlistId)
        dao.insertPlaylistSong(PlaylistSong(playlistId, songId, count))
    }

    // Removes one song from a playlist
    suspend fun removeFromPlaylist(playlistId: Long, songId: Long) {
        dao.removeFromPlaylist(playlistId, songId)
    }

    // Saves new song order in a playlist (first song = spot 0)
    suspend fun savePlaylistOrder(playlistId: Long, songs: List<Song>) {
        songs.forEachIndexed { index, song ->
            dao.setPosition(playlistId, song.id, index)
        }
    }

    // Adds a song from the phone: reads its info, saves it, returns it (runs in background)
    suspend fun importSong(uri: Uri): Song = withContext(Dispatchers.IO) {
        // Keep permission to read the file after restart
        try {
            context.contentResolver.takePersistableUriPermission(uri, Intent.FLAG_GRANT_READ_URI_PERMISSION)
        } catch (e: SecurityException) {
            // Not allowed: skip, still try to add song
        }

        // Tool that reads info stored inside audio files
        val retriever = MediaMetadataRetriever()
        // Song info (null if file doesn't have it)
        var title: String? = null
        var artist: String? = null
        var album: String? = null
        var genre: String? = null
        var year: String? = null
        var duration = 0L
        var cover: String? = null

        // Try to read song info from the file
        try {
            retriever.setDataSource(context, uri)
            title = retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_TITLE)
            artist = retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_ARTIST)
            album = retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_ALBUM)
            genre = retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_GENRE)
            year = retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_YEAR)
            // Song length in milliseconds (0 if unknown)
            duration = retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_DURATION)?.toLongOrNull() ?: 0L
            // Cover picture inside the file (if any)
            val picture = retriever.embeddedPicture
            // If file has a cover
            if (picture != null) {
                // Save cover as image in app storage
                val file = File(context.filesDir, "cover_${System.currentTimeMillis()}.jpg")
                file.writeBytes(picture)
                cover = Uri.fromFile(file).toString()
            }
        } catch (e: Exception) {
            // Can't read file info: use defaults below
        } finally {
            // Close the reader tool
            retriever.release()
        }

        // Build song, fill missing info with defaults
        val song = Song(
            // No title: use file name
            title = if (title.isNullOrBlank()) getFileName(uri) else title,
            // No artist: "Unknown Artist"
            artist = if (artist.isNullOrBlank()) "Unknown Artist" else artist,
            album = album ?: "",
            genre = genre ?: "",
            // No year: use today's date
            date = if (year.isNullOrBlank()) today() else year,
            // Link to audio file on phone
            uri = uri.toString(),
            coverUri = cover,
            duration = duration
        )
        // Save song to database, get its new ID
        val id = dao.insertSong(song)
        // Return song with its ID
        song.copy(id = id)
    }

    // Copies a picked image into app storage, returns its link (runs in background)
    suspend fun saveCover(uri: Uri): String = withContext(Dispatchers.IO) {
        // New image file with unique name
        val file = File(context.filesDir, "cover_${System.currentTimeMillis()}.jpg")
        // Copy picked image into it
        context.contentResolver.openInputStream(uri)?.use { input ->
            file.outputStream().use { output -> input.copyTo(output) }
        }
        // Return link to saved file
        Uri.fromFile(file).toString()
    }

    // Adds up storage used by songs, artwork, and app data (runs in background)
    suspend fun calculateStorage(songs: List<Song>, playlists: List<Playlist>): StorageInfo = withContext(Dispatchers.IO) {
        // Songs: size of each uploaded audio file
        val songBytes = songs.sumOf { sizeOf(it.uri) }
        // Artwork saved inside the app (cover_*.jpg files)
        val savedCovers = context.filesDir.listFiles { file -> file.name.startsWith("cover_") }.orEmpty()
        // Artwork picked from phone (playlist covers, not copied into app)
        val pickedCovers = (songs.map { it.coverUri } + playlists.map { it.coverUri })
            .filterNotNull()
            .filter { it.startsWith("content:") }
            .distinct()
        // Total artwork size
        val artworkBytes = savedCovers.sumOf { it.length() } + pickedCovers.sumOf { sizeOf(it) }
        // Everything else: song/playlist database, settings, image cache
        val databaseDir = context.getDatabasePath("x").parentFile
        val otherBytes = folderSize(databaseDir) + folderSize(File(context.filesDir, "datastore")) + folderSize(context.cacheDir)
        // Return all three sizes
        StorageInfo(songBytes, artworkBytes, otherBytes)
    }

    // Size of one file from its link (0 if missing or online)
    private fun sizeOf(uriString: String?): Long {
        // No link: size 0
        if (uriString == null) return 0L
        return try {
            val uri = Uri.parse(uriString)
            // Check link type
            when (uri.scheme) {
                // File in app storage: read size directly
                "file" -> File(uri.path ?: return 0L).length()
                // File from phone: ask Android for its size
                "content" -> context.contentResolver.query(uri, arrayOf(OpenableColumns.SIZE), null, null, null)?.use { cursor ->
                    if (cursor.moveToFirst() && !cursor.isNull(0)) cursor.getLong(0) else 0L
                } ?: 0L
                // Anything else (e.g. online): 0
                else -> 0L
            }
        // Can't read file: 0
        } catch (e: Exception) {
            0L
        }
    }

    // Total size of every file in a folder (and its sub-folders)
    private fun folderSize(folder: File?): Long {
        // No folder: size 0
        if (folder == null || !folder.exists()) return 0L
        // Add up every file inside
        return folder.walkTopDown().filter { it.isFile }.sumOf { it.length() }
    }

    // Searches online for song info, returns best match (null if none)
    suspend fun lookupSong(title: String, artist: String): SongInfo? {
        // Search by title, add artist if known
        val term = if (artist == "Unknown Artist") title else "$title $artist"
        val response = api.searchSong(term.trim())
        // First result
        return response.results.firstOrNull()
    }

    // Gets file name without extension (e.g. "song.mp3" -> "song")
    private fun getFileName(uri: Uri): String {
        // Default if name can't be found
        var name = "Unknown Song"
        // Ask Android for file info
        context.contentResolver.query(uri, null, null, null, null)?.use { cursor ->
            // Column with the file name
            val index = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
            if (index >= 0 && cursor.moveToFirst()) {
                name = cursor.getString(index) ?: name
            }
        }
        // Remove ".mp3" etc.
        return name.substringBeforeLast(".")
    }

    // Today's date (e.g. "2026-12-03")
    private fun today(): String {
        return SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date())
    }
}
