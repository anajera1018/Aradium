# Aradium - Music Player for Android

CPSC 411A Final Project

## Team Members
- Anthony I. Najera

## Project Description
Aradium is a simple offline music player for Android. You add audio files that are already on your phone, give them a name, artist, description, date and cover, and play them like you would in Spotify or Apple Music. Music keeps playing when the screen is off.

## Utilities
A lot of people have music files on their phone (old downloads, recordings, mixes, songs from friends), but most music apps are built around streaming and accounts. Aradium gives those files a simple home: one library, playlists, favorites and basic playback, with no account, no ads and no internet needed.

## Main Features
- Upload any audio file from the phone (mp3, m4a, wav, flac, ogg, ...), one or many at a time
- Reads the song's built-in title, artist, album, genre, year and cover art when it has them
- Edit name, artist, album, genre, date, description and favorite
- Add a cover from the gallery or remove it
- "Search Online" button that fills in song info and cover art (iTunes Search API)
- Play, pause, next, previous, seek, shuffle and repeat (off / all / one)
- Mini player on every page and a full Now Playing page
- Create, edit (name, description, cover) and delete playlists
- Add and remove songs in a playlist, drag songs into your own order, or sort by name, artist or order added
- Favorites, Recently Played, Most Played and Recently Added
- Search songs by name, artist, album or genre, and search playlists
- Name, dark mode, sort order and language (10 languages) saved on the phone
- Shows how much space songs, artwork and app data use
- Works with non-English song names and file names

## Pages
| Page | What it does |
|------|--------------|
| Home | Greeting, Play all / Shuffle, Recently Played, Most Played, Recently Added, Favorites |
| Library | Songs, Playlists and Favorites tabs with sorting |
| Create | Pick audio files and edit them right after adding |
| Explore | Search songs and playlists |
| User | Name, dark mode, language, library stats, storage, about |
| Edit Song | Change song info and cover |
| Playlist | Play, sort, reorder, add and remove songs |
| Now Playing | Big cover, seek bar and all playback controls |

## Technologies Used
- Kotlin
- Jetpack Compose (Material 3)
- Navigation Compose
- ViewModel + StateFlow
- Kotlin Coroutines and Flow
- Room Database
- DataStore Preferences
- Media3 ExoPlayer
- Retrofit + Gson
- Coil

## Architecture Overview
The app follows MVVM.

```
UI (Compose screens)
        |
   MusicViewModel  ---- ExoPlayer
        |
   MusicRepository
     |      |       \
  Room   DataStore   Retrofit
```

- **UI layer**: `HomeScreen`, `LibraryScreen`, `CreateScreen`, `ExploreScreen`, `UserScreen`, `EditSongScreen`, `PlaylistScreen`, `PlayerScreen`, plus `LoadingScreen` at startup. Shared pieces are in `Components.kt`, pages and tabs in `Navigation.kt`, colors in `Theme.kt` and translations in `Translations.kt`. Screens only show data and send actions to the ViewModel.
- **ViewModel**: `MusicViewModel` holds the app data as `StateFlow` (songs, playlists, settings, player, upload and lookup) and runs all work in `viewModelScope`.
- **Data layer**: `MusicRepository` is the one place data goes through. It talks to Room (`Song`, `Playlist`, `PlaylistSong`, `MusicDao`, `MusicDatabase`), DataStore (`SettingsStore`) and Retrofit (`SongApi`).
- **Playback**: `MusicViewModel` creates and controls the Media3 ExoPlayer, which keeps playing with the screen off.

## Screenshots
| Home | Library | Create |
|------|---------|--------|
| ![Home](screenshots/home.png) | ![Library](screenshots/library.png) | ![Create](screenshots/upload.png) |

| Explore | User | Now Playing |
|--------|---------|-------------|
| ![Explore](screenshots/search.png) | ![User](screenshots/general.png) | ![Player](screenshots/player.png) |

| Edit Song | Playlist |
|-----------|----------|
| ![Edit](screenshots/edit.png) | ![Playlist](screenshots/playlist.png) |

## Installation / Run Instructions
1. Clone the repo: `git clone https://github.com/anajera1018/Aradium.git`
2. Open the project folder in Android Studio or IntelliJ IDEA
3. Wait for Gradle sync to finish (JDK 17 or newer)
4. Run the `app` configuration on an emulator or phone (Android 7.0 / API 24 or newer)
5. Go to Create and pick some audio files. On an emulator, drag an mp3 onto the emulator window first so there is something to pick.

## Team Member Contributions
| Member | Contributions |
|--------|---------------|
| Anthony I. Najera | App idea and design, logo, Room database, DataStore settings, music player, ViewModel, all Compose screens, navigation, translations, Retrofit lookup, testing, README |
