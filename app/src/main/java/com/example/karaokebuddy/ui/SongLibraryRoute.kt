package com.example.karaokebuddy.ui

import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.karaokebuddy.domain.model.Song
import com.example.karaokebuddy.library.LibraryRequest
import com.example.karaokebuddy.library.LibraryViewModel

@Composable
internal fun SongLibraryRoute(
    viewModel: LibraryViewModel,
    messages: SnackbarHostState,
    onAdd: () -> Unit,
    onEdit: (Song) -> Unit,
    onSing: (Song) -> Unit,
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    LibraryMessages(viewModel, messages)
    SongLibraryScreen(
        songs = state.songs,
        progress = state.progress,
        canAdd = state.loaded,
        onAdd = onAdd,
        onEdit = onEdit,
        onSing = onSing,
        onRemove = { viewModel.send(LibraryRequest.Remove(it)) },
    )
}
