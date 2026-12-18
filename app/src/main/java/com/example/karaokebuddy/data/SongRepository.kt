package com.example.karaokebuddy.data

import com.example.karaokebuddy.data.cache.SongCache
import com.example.karaokebuddy.data.network.SongNetwork
import com.example.karaokebuddy.domain.model.Song
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.util.UUID

class SongRepository(
    private val cache: SongCache,
    private val network: SongNetwork,
) {
    private val songs = MutableStateFlow<List<Song>>(emptyList())

    fun observeSongs(): Flow<List<Song>> = songs.asStateFlow()

    suspend fun load() {
        songs.value = cache.loadSongs()
    }

    suspend fun getSong(uid: UUID): Song? = cache.loadSong(uid)

    suspend fun save(song: Song) {
        cache.saveSong(song)
        songs.value = cache.loadSongs()
        network.sendSong(song)
    }

    suspend fun delete(uid: UUID) {
        cache.removeSong(uid)
        songs.value = cache.loadSongs()
        network.removeSong(uid)
    }

    suspend fun refreshFromBackend() {
        cache.saveSongs(network.loadSongs())
        songs.value = cache.loadSongs()
    }
}
