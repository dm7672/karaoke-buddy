package com.example.karaokebuddy.ui

import androidx.compose.foundation.layout.Column
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.karaokebuddy.library.LibraryViewModel

@Composable
internal fun KaraokeRoute(
    viewModel: LibraryViewModel,
    uid: String,
    onClose: () -> Unit,
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val song = state.songs.firstOrNull { it.uid.toString() == uid }
    val audio = song?.instrumentalPath
    if (song == null || audio == null || !audio.isFile) {
        Column {
            TextButton(onClick = onClose) { Text("Назад") }
            Text("Песня ещё не готова")
        }
        return
    }
    KaraokeScreen(song, audio, onClose)
}
