// File Package name
package com.aradium.aradium

// Turns milliseconds into time text (e.g. 225000 -> "3:45")
fun formatTime(ms: Long): String {
    // Milliseconds to seconds
    val totalSeconds = ms / 1000
    // Whole minutes
    val minutes = totalSeconds / 60
    // Seconds left over
    val seconds = totalSeconds % 60
    // Join as "m:ss" (seconds always 2 digits, e.g. "3:05")
    return "$minutes:" + seconds.toString().padStart(2, '0')
}

// Sorts songs by chosen order
fun sortSongs(songs: List<Song>, order: String): List<Song> {
    return when (order) {
        // A to Z by title (ignores upper/lower case)
        "title" -> songs.sortedBy { it.title.lowercase() }
        // A to Z by artist (ignores upper/lower case)
        "artist" -> songs.sortedBy { it.artist.lowercase() }
        // Newest added first
        "date" -> songs.sortedByDescending { it.dateAdded }
        // Unknown order: leave as is
        else -> songs
    }
}