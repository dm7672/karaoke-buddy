package com.example.karaokebuddy.library

import com.example.karaokebuddy.domain.model.Song
import com.example.karaokebuddy.domain.model.SongStatus
import org.junit.Assert.assertEquals
import org.junit.Test

class LibraryReducerTest {
    @Test
    fun loadedSongsAppearInState() {
        val song = Song(name = "Кино — Группа крови", status = SongStatus.READY)
        val state = LibraryState()

        val result = reduce(state, LibraryUpdate.Loaded(listOf(song)))

        assertEquals(LibraryState(songs = listOf(song), loaded = true), result)
    }
}
