package com.example.karaokebuddy.library

import com.example.karaokebuddy.domain.model.Song

data class LibraryState(
    val songs: List<Song> = emptyList(),
    val loaded: Boolean = false,
    val message: String? = null,
)
