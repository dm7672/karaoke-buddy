package com.example.karaokebuddy.library

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.karaokebuddy.data.SongRepository
import com.example.karaokebuddy.domain.model.Song
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.io.IOException

class LibraryViewModel(private val repository: SongRepository) : ViewModel() {
    private val _state = MutableStateFlow(LibraryState())
    val state: StateFlow<LibraryState> = _state.asStateFlow()

    init {
        viewModelScope.launch {
            repository.observeSongs().collect { songs ->
                send(LibraryUpdate.Changed(songs))
            }
        }
        send(LibraryRequest.Load)
    }

    fun send(action: LibraryAction) {
        when (action) {
            is LibraryRequest -> viewModelScope.launch { run(action) }
            is LibraryUpdate -> _state.value = reduce(_state.value, action)
        }
    }

    private suspend fun run(request: LibraryRequest) {
        val loaded = _state.value.loaded
        when (request) {
            is LibraryRequest.Load -> load()
            is LibraryRequest.Save -> if (loaded) save(request.song) else send(LibraryUpdate.Unavailable)
            is LibraryRequest.Remove -> if (loaded) remove(request.song) else send(LibraryUpdate.Unavailable)
        }
    }

    private suspend fun load() {
        try {
            repository.load()
        } catch (e: Exception) {
            if (e is CancellationException) throw e
            send(LibraryUpdate.LoadFailed)
            return
        }
        send(LibraryUpdate.Loaded)
        sync()
    }

    private suspend fun save(song: Song) {
        try {
            repository.save(song)
        } catch (_: IOException) {
            send(LibraryUpdate.SaveFailed)
            return
        }
        sync()
    }

    private suspend fun remove(song: Song) {
        try {
            repository.delete(song.uid)
        } catch (_: IOException) {
            send(LibraryUpdate.RemoveFailed)
            return
        }
        sync()
    }

    private suspend fun sync() {
        try {
            repository.sync()
        } catch (_: IOException) {
            send(LibraryUpdate.SyncFailed)
        }
    }
}
