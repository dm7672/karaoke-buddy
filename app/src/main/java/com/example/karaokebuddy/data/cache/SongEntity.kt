package com.example.karaokebuddy.data.cache

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.example.karaokebuddy.domain.model.SongDifficulty
import com.example.karaokebuddy.domain.model.SongStatus

@Entity(tableName = "songs")
data class SongEntity(
    @PrimaryKey val uid: String,
    val name: String,
    val status: SongStatus,
    val color: Int,
    val sourceUrl: String?,
    val instrumentalPath: String?,
    val vocalPath: String?,
    val lyricsText: String?,
    val lyricTimings: String,
    val isFavorite: Boolean,
    val expiresAt: Long?,
    val difficulty: SongDifficulty,
    val createdAt: Long,
    val changedAt: Long,
    val isDeleted: Boolean,
    val jobId: String?,
)
