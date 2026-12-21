package com.example.karaokebuddy.data.cache

import android.database.sqlite.SQLiteException
import com.example.karaokebuddy.domain.model.Song
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.io.IOException
import java.util.UUID

class SongCache(private val dao: SongDao) {
    fun observeSongs(): Flow<List<Song>> {
        return dao.observeSongs().map { songs -> songs.map { it.toSong() } }
    }

    suspend fun loadAll(): List<Song> {
        return database { dao.loadAll().map { it.toSong() } }
    }

    suspend fun loadSong(uid: UUID): Song? {
        return database { dao.loadSong(uid.toString())?.toSong() }
    }

    suspend fun saveSong(song: Song) {
        database { dao.saveSong(song.toEntity()) }
    }

    suspend fun replaceSongs(songs: List<Song>) {
        database { dao.replaceSongs(songs.map { it.toEntity() }) }
    }

    private suspend fun <T> database(block: suspend () -> T): T {
        try {
            return block()
        } catch (e: SQLiteException) {
            throw IOException(e)
        }
    }
}
