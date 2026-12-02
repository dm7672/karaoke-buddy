package com.example.karaokebuddy.data.storage

import android.content.Context
import com.example.karaokebuddy.data.json.songsFromJson
import com.example.karaokebuddy.data.json.songsToJson
import com.example.karaokebuddy.domain.model.Song
import java.io.File
import java.util.UUID

class FileStorage internal constructor(private val file: File) {
    constructor(context: Context) : this(File(context.filesDir, "songs.json"))

    private val items = linkedMapOf<UUID, Song>()

    val songs: List<Song>
        get() = items.values.toList()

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
