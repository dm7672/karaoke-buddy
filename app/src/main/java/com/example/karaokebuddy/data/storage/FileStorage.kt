package com.example.karaokebuddy.data.storage

import android.content.Context
import com.example.karaokebuddy.data.json.songsFromJson
import com.example.karaokebuddy.data.json.songsToJson
import com.example.karaokebuddy.domain.model.Song
import java.io.File
import java.time.Instant
import java.util.UUID

class FileStorage internal constructor(
    private val file: File,
    private val now: () -> Instant = { Instant.now() },
) {
    constructor(context: Context) : this(File(context.filesDir, "songs.json"))

    private val items = linkedMapOf<UUID, Song>()

    val songs: List<Song>
        get() = songsByArchiveState(archived = false)

    val archivedSongs: List<Song>
        get() = songsByArchiveState(archived = true)

    private fun songsByArchiveState(archived: Boolean): List<Song> {
        val currentTime = now()
        return items.values.filter { song ->
            val expiresAt = song.expiresAt
            val isArchived = expiresAt != null && expiresAt <= currentTime
            isArchived == archived
        }
    }

    fun add(song: Song) {
        items[song.uid] = song
    }

    fun remove(uid: UUID) {
        items.remove(uid)
    }

    fun save() {
        file.parentFile?.mkdirs()
        file.writeText(songsToJson(items.values))
    }

    fun load() {
        if (!file.exists()) {
            items.clear()
            return
        }

        val loaded = songsFromJson(file.readText()).associateBy { it.uid }
        items.clear()
        items.putAll(loaded)
    }
}
