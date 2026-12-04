// File Package name
package com.aradium.aradium

// Import basic tools
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.http.GET
import retrofit2.http.Query

// Search answer from iTunes
data class SongSearchResponse(
    // Number of results
    val resultCount: Int = 0,
    // Found songs (empty if none)
    val results: List<SongInfo> = emptyList()
)

// Info about one found song (null if missing)
data class SongInfo(
    // Song name
    val trackName: String? = null,
    // Artist name
    val artistName: String? = null,
    // Album name
    val collectionName: String? = null,
    // Genre
    val primaryGenreName: String? = null,
    // Release date
    val releaseDate: String? = null,
    // Link to cover image (100x100)
    val artworkUrl100: String? = null
)

// Online song search commands
interface SongApi {
    // Searches iTunes for songs, returns best 1 match
    @GET("search")
    suspend fun searchSong(
        // Search words (title and artist)
        @Query("term") term: String,
        // Only music
        @Query("media") media: String = "music",
        // Only songs
        @Query("entity") entity: String = "song",
        // Only 1 result
        @Query("limit") limit: Int = 1
    ): SongSearchResponse
}

// Connection to iTunes (made once, first time it's used)
object RetrofitInstance {
    val api: SongApi by lazy {
        Retrofit.Builder()
            // iTunes web address
            .baseUrl("https://itunes.apple.com/")
            // Turns web answers into Kotlin objects
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(SongApi::class.java)
    }
}