package com.example.karaokebuddy.data.cache

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import com.example.karaokebuddy.data.json.lyricTimingsFromJson
import com.example.karaokebuddy.data.json.lyricTimingsToJson
import com.example.karaokebuddy.domain.model.Song
import java.io.File
import java.net.URI
import java.time.Instant
import java.util.UUID

fun Song.toEntity(): SongEntity {
    return SongEntity(
        uid = uid.toString(),
        name = name,
        status = status,
        color = color.toArgb(),
        sourceUrl = sourceUrl?.toString(),
        instrumentalPath = instrumentalPath?.path,
        vocalPath = vocalPath?.path,
        lyricsText = lyricsText,
        lyricTimings = lyricTimingsToJson(lyricTimings),
        isFavorite = isFavorite,
        expiresAt = expiresAt?.toEpochMilli(),
        difficulty = difficulty,
        createdAt = createdAt.toEpochMilli(),
        changedAt = changedAt.toEpochMilli(),
        isDeleted = isDeleted,
        jobId = jobId,
    )
}

fun SongEntity.toSong(): Song {
    return Song(
        uid = UUID.fromString(uid),
        name = name,
        status = status,
        color = Color(color),
        sourceUrl = sourceUrl?.let(URI::create),
        instrumentalPath = instrumentalPath?.let(::File),
        vocalPath = vocalPath?.let(::File),
        lyricsText = lyricsText,
        lyricTimings = lyricTimingsFromJson(lyricTimings),
        isFavorite = isFavorite,
        expiresAt = expiresAt?.let(Instant::ofEpochMilli),
        difficulty = difficulty,
        createdAt = Instant.ofEpochMilli(createdAt),
        changedAt = Instant.ofEpochMilli(changedAt),
        isDeleted = isDeleted,
        jobId = jobId,
    )
}
