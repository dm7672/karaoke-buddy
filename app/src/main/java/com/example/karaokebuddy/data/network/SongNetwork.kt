package com.example.karaokebuddy.data.network

import com.example.karaokebuddy.domain.model.Song
import kotlinx.coroutines.delay
import timber.log.Timber
import java.util.UUID

class SongNetwork {
    suspend fun loadSongs(): List<Song> {
        Timber.i("network: loadSongs()")
        delay(500)
        return emptyList()
    }

    suspend fun sendSong(song: Song) {
        Timber.i("network: sendSong(uid=%s, name=%s)", song.uid, song.name)
        delay(500)
    }

    suspend fun removeSong(uid: UUID) {
        Timber.i("network: removeSong(uid=%s)", uid)
        delay(500)
    }
}
