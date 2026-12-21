package com.example.karaokebuddy.ui

import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.karaokebuddy.domain.model.Song
import com.example.karaokebuddy.domain.model.SongStatus
import com.example.karaokebuddy.library.LibraryRequest
import com.example.karaokebuddy.library.LibraryViewModel
import java.util.UUID

@Composable
internal fun EditSongRoute(
    viewModel: LibraryViewModel,
    messages: SnackbarHostState,
    uid: String,
    onClose: () -> Unit,
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    LibraryMessages(viewModel, messages)
    val existing = state.songs.firstOrNull { it.uid.toString() == uid }
    val song = existing ?: remember(uid) { Song(uid = UUID.fromString(uid), name = "", status = SongStatus.QUEUED) }
    EditSongScreen(
        song = song,
        isNew = existing == null,
        progress = state.progress[song.uid],
        onBack = onClose,
        onSave = {
            viewModel.send(LibraryRequest.Save(it))
            onClose()
        },
        onPrepare = { viewModel.send(LibraryRequest.Prepare(it)) },
    )
}
