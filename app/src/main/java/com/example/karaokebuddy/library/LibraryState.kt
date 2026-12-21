package com.example.karaokebuddy.library

import com.example.karaokebuddy.domain.model.Song
import java.util.UUID

data class LibraryState(
    val songs: List<Song> = emptyList(),
    val loaded: Boolean = false,
    val progress: Map<UUID, Int> = emptyMap(),
    val message: String? = null,
)
