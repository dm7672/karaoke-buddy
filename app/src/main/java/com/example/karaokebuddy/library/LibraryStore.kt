package com.example.karaokebuddy.library

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue

class LibraryStore(private val service: LibraryService) {
    var state by mutableStateOf(LibraryState())
        private set

    fun send(action: LibraryAction) {
        val update = when (action) {
            is LibraryRequest -> service.run(action)
            is LibraryUpdate -> action
        }
        state = reduce(state, update)
    }
}
