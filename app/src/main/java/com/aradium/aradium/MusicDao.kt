// File Package name
package com.aradium.aradium

// Import basic tools
import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

// List of database commands (read, add, change, delete)
@Dao
interface MusicDao {

    // ---------- Songs ----------

    // Gets all songs, newest first (updates live)
    @Query("SELECT * FROM songs ORDER BY dateAdded DESC")
    fun getAllSongs(): Flow<List<Song>>

    // Gets one song by its ID (null if not found)
    @Query("SELECT * FROM songs WHERE id = :id")
    fun getSong(id: Long): Flow<Song?>

    // Adds a song, returns its new ID
    @Insert
    suspend fun insertSong(song: Song): Long

    // Saves changes to a song
    @Update
    suspend fun updateSong(song: Song)

    // Deletes a song
    @Delete
    suspend fun deleteSong(song: Song)

    // Song was played: add 1 to play count, save time played
    @Query("UPDATE songs SET playCount = playCount + 1, lastPlayed = :time WHERE id = :id")
    suspend fun markPlayed(id: Long, time: Long)

    // Clears play history for all songs
    @Query("UPDATE songs SET playCount = 0, lastPlayed = 0")
    suspend fun clearHistory()

    // ---------- Playlists ----------

    // Gets all playlists, A to Z (ignores upper/lower case)
    @Query("SELECT * FROM playlists ORDER BY name COLLATE NOCASE")
    fun getAllPlaylists(): Flow<List<Playlist>>

    // Gets one playlist by its ID (null if not found)
    @Query("SELECT * FROM playlists WHERE id = :id")
    fun getPlaylist(id: Long): Flow<Playlist?>

    // Adds a playlist, returns its new ID
    @Insert
    suspend fun insertPlaylist(playlist: Playlist): Long

    // Saves changes to a playlist
    @Update
    suspend fun updatePlaylist(playlist: Playlist)

    // Deletes a playlist
    @Delete
    suspend fun deletePlaylist(playlist: Playlist)

    // ---------- Songs in playlists ----------

    // Gets songs in a playlist, in playlist order
    @Query("SELECT songs.* FROM songs INNER JOIN playlist_songs ON songs.id = playlist_songs.songId WHERE playlist_songs.playlistId = :playlistId ORDER BY playlist_songs.position")
    fun getPlaylistSongs(playlistId: Long): Flow<List<Song>>

    // Adds a song to a playlist (skips if already there)
    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertPlaylistSong(item: PlaylistSong)

    // Counts songs in a playlist
    @Query("SELECT COUNT(*) FROM playlist_songs WHERE playlistId = :playlistId")
    suspend fun countPlaylistSongs(playlistId: Long): Int

    // Moves a song to a new spot in a playlist
    @Query("UPDATE playlist_songs SET position = :position WHERE playlistId = :playlistId AND songId = :songId")
    suspend fun setPosition(playlistId: Long, songId: Long, position: Int)

    // Removes one song from a playlist
    @Query("DELETE FROM playlist_songs WHERE playlistId = :playlistId AND songId = :songId")
    suspend fun removeFromPlaylist(playlistId: Long, songId: Long)

    // Removes all songs from a playlist
    @Query("DELETE FROM playlist_songs WHERE playlistId = :playlistId")
    suspend fun clearPlaylist(playlistId: Long)

    // Removes a song from every playlist (used when song is deleted)
    @Query("DELETE FROM playlist_songs WHERE songId = :songId")
    suspend fun removeSongFromAllPlaylists(songId: Long)
}