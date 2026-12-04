// File Package name
package com.aradium.aradium

// Import basic tools
import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

// App database: tables for songs, playlists, and songs in playlists (version 2)
@Database(entities = [Song::class, Playlist::class, PlaylistSong::class], version = 2, exportSchema = false)
abstract class MusicDatabase : RoomDatabase() {

    // Gives access to database commands (MusicDao.kt)
    abstract fun musicDao(): MusicDao

    // Shared parts (one for the whole app)
    companion object {
        // The one open database (null until first opened)
        @Volatile
        private var instance: MusicDatabase? = null

        // Update from version 1 to 2: adds playlist cover, keeps existing songs and playlists
        private val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                // Add cover column to playlists table
                db.execSQL("ALTER TABLE playlists ADD COLUMN coverUri TEXT")
            }
        }

        // Gets the database (opens it the first time)
        fun getDatabase(context: Context): MusicDatabase {
            // Use open database if there is one, else open it (one at a time)
            return instance ?: synchronized(this) {
                // Open database file "music_database"
                val db = Room.databaseBuilder(context.applicationContext, MusicDatabase::class.java, "music_database")
                    // Use version 1 to 2 update
                    .addMigrations(MIGRATION_1_2)
                    // If no update exists, start fresh (wipes data)
                    .fallbackToDestructiveMigration()
                    .build()
                // Save it for next time
                instance = db
                // Return the database
                db
            }
        }
    }
}