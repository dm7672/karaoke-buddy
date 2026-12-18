package com.example.karaokebuddy.ui

import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import com.example.karaokebuddy.domain.model.Song
import com.example.karaokebuddy.domain.model.SongStatus
import com.example.karaokebuddy.library.LibraryRequest
import com.example.karaokebuddy.library.LibraryStore
import java.util.UUID

@Composable
internal fun EditSongRoute(
    store: LibraryStore,
    messages: SnackbarHostState,
    uid: String,
    onClose: () -> Unit,
) {
    val state = store.state
    LibraryMessages(store, messages)
    val existing = state.songs.firstOrNull { it.uid.toString() == uid }
    val song = existing ?: remember(uid) { Song(uid = UUID.fromString(uid), name = "", status = SongStatus.QUEUED) }
    EditSongScreen(
        song = song,
        isNew = existing == null,
        onBack = onClose,
        onSave = {
            store.send(LibraryRequest.Save(it))
            onClose()
        },
    )
}
