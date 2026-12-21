package com.example.karaokebuddy.library

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.karaokebuddy.data.SongRepository
import com.example.karaokebuddy.data.network.JobFailedException
import com.example.karaokebuddy.domain.model.Song
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.launch
import java.io.IOException
import java.util.UUID

class LibraryViewModel(private val repository: SongRepository) : ViewModel() {
    private val _state = MutableStateFlow(LibraryState())
    val state: StateFlow<LibraryState> = _state.asStateFlow()
    private val busySongs = mutableSetOf<UUID>()

    init {
        viewModelScope.launch {
            repository.observeSongs()
                .catch { send(LibraryUpdate.LoadFailed) }
                .collect { songs -> send(LibraryUpdate.Changed(songs)) }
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
            is LibraryRequest.Prepare -> if (loaded) busy(request.song.uid) { prepare(request.song) } else send(LibraryUpdate.Unavailable)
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
        for (uid in repository.pendingKaraoke()) {
            viewModelScope.launch { busy(uid) { follow(uid) } }
        }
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

    private suspend fun busy(uid: UUID, block: suspend () -> Unit) {
        if (!busySongs.add(uid)) return
        try {
            block()
        } finally {
            busySongs.remove(uid)
        }
    }

    private suspend fun prepare(song: Song) {
        try {
            repository.save(song)
        } catch (_: IOException) {
            send(LibraryUpdate.SaveFailed)
            return
        }
        try {
            repository.startKaraoke(song.uid)
        } catch (e: IOException) {
            send(LibraryUpdate.KaraokeFailed((e as? JobFailedException)?.message))
            return
        }
        sync()
        follow(song.uid)
    }

    private suspend fun follow(uid: UUID) {
        try {
            repository.finishKaraoke(uid) { send(LibraryUpdate.Progress(uid, it)) }
        } catch (e: JobFailedException) {
            send(LibraryUpdate.KaraokeFailed(e.message))
        } catch (_: IOException) {
            send(LibraryUpdate.KaraokeFailed(null))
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
