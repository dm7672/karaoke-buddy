package com.example.karaokebuddy.ui

import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.karaokebuddy.library.LibraryUpdate
import com.example.karaokebuddy.library.LibraryViewModel

@Composable
internal fun LibraryMessages(viewModel: LibraryViewModel, messages: SnackbarHostState) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val message = state.message
    LaunchedEffect(message) {
        if (message != null) {
            messages.showSnackbar(message)
            viewModel.send(LibraryUpdate.MessageShown)
        }
    }
}
