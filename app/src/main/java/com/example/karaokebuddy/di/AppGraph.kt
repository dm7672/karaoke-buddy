package com.example.karaokebuddy.di

import android.content.Context
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.karaokebuddy.data.SongRepository
import com.example.karaokebuddy.data.cache.SongCache
import com.example.karaokebuddy.data.network.SongNetwork
import com.example.karaokebuddy.data.storage.FileStorage
import com.example.karaokebuddy.library.LibraryViewModel
import java.io.File
import java.time.Instant

class AppGraph(context: Context) {
    private val storage = FileStorage(File(context.filesDir, "songs.json")) { Instant.now() }
    private val cache = SongCache(storage)
    private val network = SongNetwork()
    private val repository = SongRepository(cache, network)
    val libraryViewModelFactory = viewModelFactory {
        initializer { LibraryViewModel(repository) }
    }
}
