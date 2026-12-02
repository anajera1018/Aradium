// File Package name
package com.aradium.aradium

// Import basic tools
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.LibraryAdd
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController

@Composable
// Function for Create Screen
fun CreateScreen(viewModel: MusicViewModel, navController: NavController) {
    // Gets upload status
    val uploadState by viewModel.uploadState.collectAsState()
    // Gets player status
    val playerState by viewModel.playerState.collectAsState()
    // Opens phone file picker, then uploads chosen files
    val launcher = rememberLauncherForActivityResult(ActivityResultContracts.OpenMultipleDocuments()) { uris ->
        viewModel.uploadSongs(uris)
    }

    // Stacks items vertically
    Column(
        // Fill screen, add space around edges
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp) // Layout: space around element
    ) {
        // Page title (bold, large text)
        Text(t("Create"), style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)
        // Vertical gap
        Spacer(Modifier.height(16.dp))

        // Grey box (color/shape from Theme.kt)
        Card(modifier = Modifier.fillMaxWidth()) {
            // Stacks box items, centered
            Column(
                // Full width, space inside box
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(24.dp),
                // Center items horizontally
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // Upload icon (theme color, large)
                Icon(
                    Icons.Filled.LibraryAdd,
                    contentDescription = null,
                    // Icon Color
                    tint = MaterialTheme.colorScheme.primary,
                    // Element Size
                    modifier = Modifier.size(64.dp)
                )
                // Vertical gap
                Spacer(Modifier.height(8.dp))
                // Filled button: opens file picker (off while uploading)
                Button(
                    onClick = { launcher.launch(arrayOf("audio/*")) },
                    enabled = !uploadState.isLoading
                ) {
                    // Button text
                    Text(t("Upload Music"))
                }
                // Vertical gap
                Spacer(Modifier.height(12.dp))
                // Title for Supported Formats (bold)
                Text(t("Supported Formats"), fontWeight = FontWeight.Bold)
                // List of Supported Formats
                val formats = listOf("mp3", "m4a", "mka", "aac", "amr", "flac", "ogg", "opus", "wav")
                // Loop through each format
                formats.forEach { format ->
                    // Display format as list (Faded)
                    Text(" $format", modifier = Modifier.alpha(0.6f))
                }
            }
        }

        // Vertical gap
        Spacer(Modifier.height(16.dp)) // Layout: vertical gap

        // If uploading
        if (uploadState.isLoading) {
            // Lines items up side by side, centered vertically
            Row(verticalAlignment = Alignment.CenterVertically) {
                // Element size
                CircularProgressIndicator(modifier = Modifier.size(24.dp))
                // Horizontal gap
                Spacer(Modifier.width(12.dp))
                // Loading text
                Text(t("Adding..."))
            }
        }

        // Gets error message (if any)
        val error = uploadState.error
        // If there is an error
        if (error != null) {
            // Show error in red (error color)
            Text(translateUploadError(error), color = MaterialTheme.colorScheme.error)
        }

        // If songs were just added
        if (uploadState.uploaded.isNotEmpty()) {
            // Lines items up side by side, centered vertically
            Row(verticalAlignment = Alignment.CenterVertically) {
                // Bold count of added songs, takes leftover space
                Text(
                    t("Just Added - %s", uploadState.uploaded.size),
                    // Font Style (Bold)
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.weight(1f)
                )
                // Text-only button: clears the list
                TextButton(onClick = { viewModel.clearUploads() }) { Text(t("Clear")) }
            }
            // Scrollable list of added songs
            LazyColumn {
                // One row per song
                items(uploadState.uploaded, key = { it.id }) { song ->
                    // Song row: highlight if playing, tap to play
                    SongRow(
                        song = song,
                        isCurrent = song.id == playerState.currentSongId,
                        onClick = { viewModel.playSongs(listOf(song)) }
                    ) {
                        // Edit button: opens Edit Song Screen
                        IconButton(onClick = { navController.navigate("edit/${song.id}") }) {
                            Icon(Icons.Filled.Edit, contentDescription = "Edit")
                        }
                    }
                }
            }
        }
    }
}