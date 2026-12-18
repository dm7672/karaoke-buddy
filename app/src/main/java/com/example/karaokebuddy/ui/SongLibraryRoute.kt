package com.example.karaokebuddy.ui

import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import com.example.karaokebuddy.domain.model.Song
import com.example.karaokebuddy.library.LibraryRequest
import com.example.karaokebuddy.library.LibraryStore

@Composable
internal fun SongLibraryRoute(
    store: LibraryStore,
    messages: SnackbarHostState,
    onAdd: () -> Unit,
    onEdit: (Song) -> Unit,
) {
    val state = store.state
    LibraryMessages(store, messages)
    SongLibraryScreen(
        songs = state.songs,
        canAdd = state.loaded,
        onAdd = onAdd,
        onEdit = onEdit,
        onRemove = { store.send(LibraryRequest.Remove(it)) },
    )
}
