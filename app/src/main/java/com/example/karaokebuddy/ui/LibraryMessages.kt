package com.example.karaokebuddy.ui

import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import com.example.karaokebuddy.library.LibraryStore
import com.example.karaokebuddy.library.LibraryUpdate

@Composable
internal fun LibraryMessages(store: LibraryStore, messages: SnackbarHostState) {
    val message = store.state.message
    LaunchedEffect(message) {
        if (message != null) {
            messages.showSnackbar(message)
            store.send(LibraryUpdate.MessageShown)
        }
    }
}
