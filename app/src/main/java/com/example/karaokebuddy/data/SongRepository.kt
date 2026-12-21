package com.example.karaokebuddy.data

import com.example.karaokebuddy.data.cache.SongCache
import com.example.karaokebuddy.data.network.JobFailedException
import com.example.karaokebuddy.data.network.JobNetwork
import com.example.karaokebuddy.data.network.SongNetwork
import com.example.karaokebuddy.data.network.UnsynchronizedException
import com.example.karaokebuddy.domain.model.Song
import com.example.karaokebuddy.domain.model.SongStatus
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import java.io.File
import java.time.Instant
import java.time.temporal.ChronoUnit
import java.util.UUID

class SongRepository(
    private val cache: SongCache,
    private val network: SongNetwork,
    private val jobs: JobNetwork,
    private val audioDir: File,
    private val demo: DemoSong,
) {
    private val songs = MutableStateFlow<List<Song>>(emptyList())
    private val mutex = Mutex()

    fun observeSongs(): Flow<List<Song>> = songs.asStateFlow()

    suspend fun load() {
        if (cache.loadAll().isEmpty()) save(demo.copyTo(audioDir))
        songs.value = cache.loadSongs()
    }

    suspend fun getSong(uid: UUID): Song? = cache.loadSong(uid)?.takeIf { !it.isDeleted }

    suspend fun save(song: Song) {
        mutex.withLock {
            val old = cache.loadSong(song.uid)
            val time = changeTime(old)
            cache.saveSong(song.copy(createdAt = old?.createdAt ?: time, changedAt = time))
            songs.value = cache.loadSongs()
        }
    }

    suspend fun delete(uid: UUID) {
        mutex.withLock {
            val song = cache.loadSong(uid) ?: return
            cache.saveSong(song.copy(changedAt = changeTime(song), isDeleted = true))
            songs.value = cache.loadSongs()
        }
    }

    suspend fun sync() {
        mutex.withLock {
            var done = false
            try {
                val local = cache.loadAll()
                val synced = try {
                    network.sendSongs(local.filter { !it.isDeleted })
                } catch (_: UnsynchronizedException) {
                    network.sendSongs(mergeSongs(network.loadSongs(), local))
                }
                cache.replaceSongs(withLocalFields(synced, local))
                deleteRemovedFiles(synced, local)
                done = true
            } finally {
                if (!done) network.forgetRevision()
            }
            songs.value = cache.loadSongs()
        }
    }

    suspend fun startKaraoke(uid: UUID) {
        val song = getSong(uid) ?: return
        val jobId = jobs.start(song)
        update(uid) { it.copy(status = SongStatus.PROCESSING, jobId = jobId) }
    }

    suspend fun finishKaraoke(uid: UUID, onProgress: (Int) -> Unit) {
        val jobId = getSong(uid)?.jobId ?: return
        val file = File(audioDir, "$uid.m4a")
        val karaoke = try {
            jobs.await(jobId, onProgress)
            jobs.download(jobId, file)
        } catch (e: JobFailedException) {
            update(uid) { it.copy(status = SongStatus.ERROR, jobId = null) }
            throw e
        }
        update(uid) {
            it.copy(
                status = SongStatus.READY,
                jobId = null,
                lyricsText = karaoke.lyricsText,
                lyricTimings = karaoke.lyricTimings,
                instrumentalPath = file,
            )
        }
    }

    fun pendingKaraoke(): List<UUID> = songs.value.filter { it.jobId != null }.map { it.uid }

    private suspend fun update(uid: UUID, change: (Song) -> Song) {
        mutex.withLock {
            val old = cache.loadSong(uid)?.takeIf { !it.isDeleted } ?: return
            cache.saveSong(change(old).copy(changedAt = changeTime(old)))
            songs.value = cache.loadSongs()
        }
    }

    private fun changeTime(old: Song?): Instant {
        val time = Instant.now().truncatedTo(ChronoUnit.SECONDS)
        val previous = old?.changedAt ?: return time
        return if (time > previous) time else previous.plusSeconds(1)
    }

    private suspend fun deleteRemovedFiles(synced: List<Song>, local: List<Song>) {
        val kept = synced.map { it.uid }.toSet()
        withContext(Dispatchers.IO) {
            for (song in local) {
                if (song.uid !in kept) song.instrumentalPath?.delete()
            }
        }
    }

    private fun withLocalFields(synced: List<Song>, local: List<Song>): List<Song> {
        val localByUid = local.associateBy { it.uid }
        return synced.map { song ->
            val old = localByUid[song.uid]
            val stuck = song.status == SongStatus.PROCESSING && old?.jobId == null
            song.copy(
                status = if (stuck) SongStatus.ERROR else song.status,
                instrumentalPath = old?.instrumentalPath,
                vocalPath = old?.vocalPath,
                jobId = old?.jobId,
            )
        }
    }
}
