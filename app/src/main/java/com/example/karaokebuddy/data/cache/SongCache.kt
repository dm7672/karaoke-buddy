package com.example.karaokebuddy.data.cache

import com.example.karaokebuddy.data.storage.FileStorage
import com.example.karaokebuddy.domain.model.Song
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.IOException
import java.util.UUID

class SongCache(private val storage: FileStorage) {
    private var loaded = false

    suspend fun loadSongs(): List<Song> {
        return withContext(Dispatchers.IO) {
            synchronized(storage) {
                storage.load()
                loaded = true
                storage.songs + storage.archivedSongs
            }
        }
    }

    suspend fun saveSongs(songs: List<Song>) {
        withContext(Dispatchers.IO) {
            synchronized(storage) {
                loadIfNeeded()
                for (song in songs) {
                    storage.add(song)
                }
                write()
            }
        }
    }

    suspend fun loadSong(uid: UUID): Song? {
        return withContext(Dispatchers.IO) {
            synchronized(storage) {
                loadIfNeeded()
                (storage.songs + storage.archivedSongs).firstOrNull { it.uid == uid }
            }
        }
    }

    suspend fun saveSong(song: Song) {
        withContext(Dispatchers.IO) {
            synchronized(storage) {
                loadIfNeeded()
                storage.add(song)
                write()
            }
        }
    }

    suspend fun removeSong(uid: UUID) {
        withContext(Dispatchers.IO) {
            synchronized(storage) {
                loadIfNeeded()
                storage.remove(uid)
                write()
            }
        }
    }

    private fun loadIfNeeded() {
        if (!loaded) {
            storage.load()
            loaded = true
        }
    }

    private fun write() {
        try {
            storage.save()
        } catch (e: IOException) {
            storage.load()
            throw e
        }
    }
}
