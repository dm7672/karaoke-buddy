package com.example.karaokebuddy.data

import android.content.res.AssetManager
import com.example.karaokebuddy.data.network.JobResult
import com.example.karaokebuddy.data.network.karaokeOf
import com.example.karaokebuddy.domain.model.Song
import com.example.karaokebuddy.domain.model.SongStatus
import com.google.gson.Gson
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.util.UUID

class DemoSong(private val assets: AssetManager, private val gson: Gson) {
    suspend fun copyTo(dir: File): Song {
        return withContext(Dispatchers.IO) {
            val result = assets.open("demo/twinkle.json").reader().use { gson.fromJson(it, JobResult::class.java) }
            val song = Song(
                uid = UUID.fromString("c515ce76-6a2d-4503-88d6-172c13b9a35d"),
                name = "Twinkle, Twinkle, Little Star",
                status = SongStatus.READY,
            )
            val file = File(dir, "${song.uid}.m4a")
            dir.mkdirs()
            assets.open(result.instrumentalUrl).use { input -> file.outputStream().use { input.copyTo(it) } }
            val karaoke = karaokeOf(result)
            song.copy(lyricsText = karaoke.lyricsText, lyricTimings = karaoke.lyricTimings, instrumentalPath = file)
        }
    }
}
