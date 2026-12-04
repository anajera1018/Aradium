// File Package name
package com.aradium.aradium

// Import basic tools
import androidx.room.Entity
import androidx.room.PrimaryKey

// One song (saved in "songs" table)
@Entity(tableName = "songs")
data class Song(
    // Unique ID (made automatically)
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    // Song name
    val title: String,
    // Artist name
    val artist: String = "Unknown Artist",
    // Album name (empty if none)
    val album: String = "",
    // Genre (empty if none)
    val genre: String = "",
    // Notes about the song (empty if none)
    val description: String = "",
    // Release date or year (empty if none)
    val date: String = "",
    // Link to audio file on phone
    val uri: String,
    // Link to cover image (null if none)
    val coverUri: String? = null,
    // Song length (milliseconds)
    val duration: Long = 0,
    // Marked as favorite
    val favorite: Boolean = false,
    // Times played
    val playCount: Int = 0,
    // Last time played (0 = never)
    val lastPlayed: Long = 0,
    // When song was added (time in milliseconds)
    val dateAdded: Long = System.currentTimeMillis()
)
