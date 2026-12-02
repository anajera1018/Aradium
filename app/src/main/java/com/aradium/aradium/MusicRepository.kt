package com.aradium.aradium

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
    val total: Long get() = songs + artwork + other
}

// Bytes split into number + unit in current language (e.g. "12.3", "Mb")
fun sizeParts(bytes: Long): Pair<String, String> {
    val units = listOf("B", "Kb", "Mb", "Gb")
    var size = bytes.toDouble()
    var unit = 0
    while (size >= 1024 && unit < units.size - 1) {
        size /= 1024
        unit++
    }
    val number = if (unit == 0) bytes.toString() else String.format(Locale.US, "%.1f", size)
    return number to t(units[unit])
}

// Bytes as easy-to-read size (e.g. "12.3 Mb")
fun formatSize(bytes: Long): String {
    val (number, unit) = sizeParts(bytes)
    return "$number $unit"
}

class MusicRepository(private val context: Context) {

    private val dao = MusicDatabase.getDatabase(context).musicDao()
    private val api = RetrofitInstance.api

    val allSongs: Flow<List<Song>> = dao.getAllSongs()
    val allPlaylists: Flow<List<Playlist>> = dao.getAllPlaylists()

    fun getSong(id: Long): Flow<Song?> = dao.getSong(id)
    fun getPlaylist(id: Long): Flow<Playlist?> = dao.getPlaylist(id)
    fun getPlaylistSongs(id: Long): Flow<List<Song>> = dao.getPlaylistSongs(id)

    suspend fun updateSong(song: Song) = dao.updateSong(song)

    suspend fun deleteSong(song: Song) {
        dao.removeSongFromAllPlaylists(song.id)
        dao.deleteSong(song)
    }

    suspend fun markPlayed(id: Long) = dao.markPlayed(id, System.currentTimeMillis())

    suspend fun clearHistory() = dao.clearHistory()

    suspend fun createPlaylist(name: String, description: String): Long {
        return dao.insertPlaylist(Playlist(name = name, description = description))
    }

    suspend fun updatePlaylist(playlist: Playlist) = dao.updatePlaylist(playlist)

    suspend fun deletePlaylist(playlist: Playlist) {
        dao.clearPlaylist(playlist.id)
        dao.deletePlaylist(playlist)
    }

    suspend fun addToPlaylist(playlistId: Long, songId: Long) {
        val count = dao.countPlaylistSongs(playlistId)
        dao.insertPlaylistSong(PlaylistSong(playlistId, songId, count))
    }

    suspend fun removeFromPlaylist(playlistId: Long, songId: Long) {
        dao.removeFromPlaylist(playlistId, songId)
    }

    suspend fun savePlaylistOrder(playlistId: Long, songs: List<Song>) {
        songs.forEachIndexed { index, song ->
            dao.setPosition(playlistId, song.id, index)
        }
    }

    suspend fun importSong(uri: Uri): Song = withContext(Dispatchers.IO) {
        try {
            context.contentResolver.takePersistableUriPermission(uri, Intent.FLAG_GRANT_READ_URI_PERMISSION)
        } catch (e: SecurityException) {
        }

        val retriever = MediaMetadataRetriever()
        var title: String? = null
        var artist: String? = null
        var album: String? = null
        var genre: String? = null
        var year: String? = null
        var duration = 0L
        var cover: String? = null

        try {
            retriever.setDataSource(context, uri)
            title = retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_TITLE)
            artist = retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_ARTIST)
            album = retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_ALBUM)
            genre = retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_GENRE)
            year = retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_YEAR)
            duration = retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_DURATION)?.toLongOrNull() ?: 0L
            val picture = retriever.embeddedPicture
            if (picture != null) {
                val file = File(context.filesDir, "cover_${System.currentTimeMillis()}.jpg")
                file.writeBytes(picture)
                cover = Uri.fromFile(file).toString()
            }
        } catch (e: Exception) {
        } finally {
            retriever.release()
        }

        val song = Song(
            title = if (title.isNullOrBlank()) getFileName(uri) else title,
            artist = if (artist.isNullOrBlank()) "Unknown Artist" else artist,
            album = album ?: "",
            genre = genre ?: "",
            date = if (year.isNullOrBlank()) today() else year,
            uri = uri.toString(),
            coverUri = cover,
            duration = duration
        )
        val id = dao.insertSong(song)
        song.copy(id = id)
    }

    suspend fun saveCover(uri: Uri): String = withContext(Dispatchers.IO) {
        val file = File(context.filesDir, "cover_${System.currentTimeMillis()}.jpg")
        context.contentResolver.openInputStream(uri)?.use { input ->
            file.outputStream().use { output -> input.copyTo(output) }
        }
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
        val artworkBytes = savedCovers.sumOf { it.length() } + pickedCovers.sumOf { sizeOf(it) }
        // Everything else: song/playlist database, settings, image cache
        val databaseDir = context.getDatabasePath("x").parentFile
        val otherBytes = folderSize(databaseDir) + folderSize(File(context.filesDir, "datastore")) + folderSize(context.cacheDir)
        StorageInfo(songBytes, artworkBytes, otherBytes)
    }

    // Size of one file from its link (0 if missing or online)
    private fun sizeOf(uriString: String?): Long {
        if (uriString == null) return 0L
        return try {
            val uri = Uri.parse(uriString)
            when (uri.scheme) {
                "file" -> File(uri.path ?: return 0L).length()
                "content" -> context.contentResolver.query(uri, arrayOf(OpenableColumns.SIZE), null, null, null)?.use { cursor ->
                    if (cursor.moveToFirst() && !cursor.isNull(0)) cursor.getLong(0) else 0L
                } ?: 0L
                else -> 0L
            }
        } catch (e: Exception) {
            0L
        }
    }

    // Total size of every file in a folder (and its sub-folders)
    private fun folderSize(folder: File?): Long {
        if (folder == null || !folder.exists()) return 0L
        return folder.walkTopDown().filter { it.isFile }.sumOf { it.length() }
    }

    suspend fun lookupSong(title: String, artist: String): SongInfo? {
        val term = if (artist == "Unknown Artist") title else "$title $artist"
        val response = api.searchSong(term.trim())
        return response.results.firstOrNull()
    }

    private fun getFileName(uri: Uri): String {
        var name = "Unknown Song"
        context.contentResolver.query(uri, null, null, null, null)?.use { cursor ->
            val index = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
            if (index >= 0 && cursor.moveToFirst()) {
                name = cursor.getString(index) ?: name
            }
        }
        return name.substringBeforeLast(".")
    }

    private fun today(): String {
        return SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date())
    }
}
