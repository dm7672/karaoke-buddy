package com.example.karaokebuddy.data.cache

import androidx.room.Dao
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Upsert
import kotlinx.coroutines.flow.Flow

@Dao
interface SongDao {
    @Query("SELECT * FROM songs WHERE isDeleted = 0 ORDER BY createdAt")
    fun observeSongs(): Flow<List<SongEntity>>

    @Query("SELECT * FROM songs ORDER BY createdAt")
    suspend fun loadAll(): List<SongEntity>

    @Query("SELECT * FROM songs WHERE uid = :uid")
    suspend fun loadSong(uid: String): SongEntity?

    @Upsert
    suspend fun saveSong(song: SongEntity)

    @Upsert
    suspend fun saveSongs(songs: List<SongEntity>)

    @Query("DELETE FROM songs")
    suspend fun deleteAll()

    @Transaction
    suspend fun replaceSongs(songs: List<SongEntity>) {
        deleteAll()
        saveSongs(songs)
    }
}
