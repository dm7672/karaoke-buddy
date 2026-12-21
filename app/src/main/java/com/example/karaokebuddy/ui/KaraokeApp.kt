package com.example.karaokebuddy.ui

import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.karaokebuddy.library.LibraryViewModel
import java.util.UUID

private const val LIBRARY = "library"
private const val EDIT_SONG = "song?uid={uid}"
private const val KARAOKE = "karaoke/{uid}"

@Composable
internal fun KaraokeApp(libraryViewModel: LibraryViewModel) {
    val nav = rememberNavController()
    val messages = remember { SnackbarHostState() }

    Scaffold(snackbarHost = { SnackbarHost(messages) }) { padding ->
        NavHost(nav, LIBRARY, Modifier.padding(padding).consumeWindowInsets(padding)) {
            composable(LIBRARY) {
                SongLibraryRoute(
                    viewModel = libraryViewModel,
                    messages = messages,
                    onAdd = { nav.navigate("song") { launchSingleTop = true } },
                    onEdit = { nav.navigate("song?uid=${it.uid}") { launchSingleTop = true } },
                    onSing = { nav.navigate("karaoke/${it.uid}") { launchSingleTop = true } },
                )
            }
            composable(KARAOKE) { entry ->
                KaraokeRoute(
                    viewModel = libraryViewModel,
                    uid = entry.arguments?.getString("uid").orEmpty(),
                    onClose = { nav.popBackStack() },
                )
            }
            composable(
                route = EDIT_SONG,
                arguments = listOf(navArgument("uid") { type = NavType.StringType; nullable = true; defaultValue = null }),
            ) { entry ->
                val uid = rememberSaveable {
                    entry.arguments?.getString("uid") ?: UUID.randomUUID().toString()
                }
                EditSongRoute(
                    viewModel = libraryViewModel,
                    messages = messages,
                    uid = uid,
                    onClose = { nav.popBackStack() },
                )
            }
        }
    }
}
