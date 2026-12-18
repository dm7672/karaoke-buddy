package com.example.karaokebuddy.library

import com.example.karaokebuddy.data.storage.FileStorage
import com.example.karaokebuddy.domain.model.Song
import java.io.IOException

class LibraryService(private val storage: FileStorage) {
    private var loaded = false

    fun run(request: LibraryRequest): LibraryUpdate {
        return when (request) {
            is LibraryRequest.Load -> load()
            is LibraryRequest.Save -> if (loaded) save(request.song) else LibraryUpdate.Unavailable
            is LibraryRequest.Remove -> if (loaded) remove(request.song) else LibraryUpdate.Unavailable
        }
    }

    private fun load(): LibraryUpdate {
        return try {
            storage.load()
            loaded = true
            LibraryUpdate.Loaded(allSongs())
        } catch (_: Exception) {
            LibraryUpdate.LoadFailed
        }
    }

    private fun save(song: Song): LibraryUpdate {
        val previous = allSongs().firstOrNull { it.uid == song.uid }
        storage.add(song)
        return try {
            storage.save()
            LibraryUpdate.Changed(allSongs())
        } catch (_: IOException) {
            if (previous == null) storage.remove(song.uid) else storage.add(previous)
            LibraryUpdate.SaveFailed
        }
    }

    private fun remove(song: Song): LibraryUpdate {
        storage.remove(song.uid)
        return try {
            storage.save()
            LibraryUpdate.Changed(allSongs())
        } catch (_: IOException) {
            storage.add(song)
            LibraryUpdate.RemoveFailed
        }
    }

    private fun allSongs(): List<Song> {
        return storage.songs + storage.archivedSongs
    }
}
