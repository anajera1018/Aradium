// File Package name
package com.aradium.aradium

// Import basic tools
import androidx.room.Entity
import androidx.room.PrimaryKey

// One playlist (saved in "playlists" table)
@Entity(tableName = "playlists")
data class Playlist(
    // Unique ID (made automatically)
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    // Playlist name
    val name: String,
    // Playlist description (empty if none)
    val description: String = "",
    // Link to cover image (null if none)
    val coverUri: String? = null,
    // When playlist was made (time in milliseconds)
    val dateCreated: Long = System.currentTimeMillis()
)

// Links a song to a playlist (saved in "playlist_songs" table, each pair only once)
@Entity(tableName = "playlist_songs", primaryKeys = ["playlistId", "songId"])
data class PlaylistSong(
    // Which playlist
    val playlistId: Long,
    // Which song
    val songId: Long,
    // Spot in playlist (0 = first)
    val position: Int
)