package com.example.karaokebuddy.di

import android.content.Context
import com.example.karaokebuddy.data.storage.FileStorage
import com.example.karaokebuddy.library.LibraryService
import com.example.karaokebuddy.library.LibraryStore
import java.io.File
import java.time.Instant

class AppGraph(context: Context) {
    private val storage = FileStorage(File(context.filesDir, "songs.json")) { Instant.now() }
    private val service = LibraryService(storage)
    val libraryStore = LibraryStore(service)
}
