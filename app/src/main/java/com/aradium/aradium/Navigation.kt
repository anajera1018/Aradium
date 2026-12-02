// File Package name
package com.aradium.aradium

// Import basic tools
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.LibraryMusic
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument

// Class for menu tabs
sealed class Screen(val route: String, val label: String, val icon: ImageVector) {
    // Icon and label for Home screen
    object Home : Screen("home", "Home", Icons.Filled.Home)
    // Icon and label for Library screen
    object Library : Screen("library", "Library", Icons.Filled.LibraryMusic)
    // Icon and label for Create screen
    object Create : Screen("create", "Create", Icons.Filled.Add)
    // Icon and label for Explore screen
    object Explore : Screen("explore", "Explore", Icons.Filled.Search)
    // Icon and label for User screen
    object User : Screen("user", "User", Icons.Filled.Settings)
}

// Declare and initialize Bottom Items Tabs
val bottomItems = listOf(Screen.Home, Screen.Library, Screen.Create, Screen.Explore, Screen.User)

@Composable
// Function for Main Screen
fun MainScreen(viewModel: MusicViewModel) {
    // Controls page switching
    val navController = rememberNavController()
    // Tracks current page
    val backStackEntry by navController.currentBackStackEntryAsState()
    // Current page name
    val currentRoute = backStackEntry?.destination?.route
    // Gets song list
    val songs by viewModel.songs.collectAsState()
    // Gets player status
    val playerState by viewModel.playerState.collectAsState()
    // Finds playing song
    val currentSong = songs?.find { it.id == playerState.currentSongId }

    // Basic Screen layout
    Scaffold(
        // Bottom bar area
        bottomBar = {
            // Stacks items vertically
            Column {
                // If current song is playing and current route is not "player"
                if (currentSong != null && currentRoute != "player") {
                    // Show mini player
                    MiniPlayer(currentSong, playerState, viewModel) {
                        navController.navigate("player")
                    }
                }
                // Bottom navigation tab bar (colors from Theme.kt)
                NavigationBar {
                    // Loop through each tab
                    bottomItems.forEach { screen ->
                        // One tab button
                        NavigationBarItem(
                            // Highlight if current page
                            selected = currentRoute == screen.route,
                            // When tapped
                            onClick = {
                                // Go to this tab
                                navController.navigate(screen.route) {
                                    // Don't stack pages
                                    popUpTo(navController.graph.findStartDestination().id) {
                                        saveState = true
                                    }
                                    // Avoid duplicate pages
                                    launchSingleTop = true
                                    // Restore previous state
                                    restoreState = true
                                }
                            },
                            // Tab Icon
                            icon = { Icon(screen.icon, contentDescription = screen.label) },
                            // Tab Text
                            label = { Text(t(screen.label)) }
                        )
                    }
                }
            }
        }

    // Main content area
    ) { innerPadding ->
        // Holds all screen and switches for navigation
        NavHost(
            // Uses screen controller
            navController = navController,
            // First screen shown: Home
            startDestination = Screen.Home.route,
            // Adds space around element
            modifier = Modifier.padding(innerPadding)
        ) {
            // Link Navigation tabs to Screen pages
            composable(Screen.Home.route) { HomeScreen(viewModel, navController) }
            composable(Screen.Library.route) { LibraryScreen(viewModel, navController) }
            composable(Screen.Create.route) { CreateScreen(viewModel, navController) }
            composable(Screen.Explore.route) { ExploreScreen(viewModel, navController) }
            composable(Screen.User.route) { UserScreen(viewModel) }

            // Full Player Screen
            composable("player") { PlayerScreen(viewModel, navController) }

            // Edit Song Screen - needs a Song ID
            composable(
                "edit/{songId}",
                // Song ID is a whole number
                arguments = listOf(navArgument("songId") { type = NavType.LongType })
            ) { entry ->
                // Get Song ID (0 if missing)
                val songId = entry.arguments?.getLong("songId") ?: 0L
                // Open Edit Screen for that song
                EditSongScreen(viewModel, navController, songId)
            }
            // Playlist screen - needs a Playlist ID
            composable(
                "playlist/{playlistId}",
                // Playlist ID is a whole number
                arguments = listOf(navArgument("playlistId") { type = NavType.LongType })
            ) { entry ->
                // Get Playlist ID (0 if missing)
                val playlistId = entry.arguments?.getLong("playlistId") ?: 0L
                // Open Playlist Screen
                PlaylistScreen(viewModel, navController, playlistId)
            }
        }
    }
}