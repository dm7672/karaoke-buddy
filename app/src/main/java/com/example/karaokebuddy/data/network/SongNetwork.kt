package com.example.karaokebuddy.data.network

import com.example.karaokebuddy.domain.model.Song
import com.google.gson.Gson
import com.google.gson.JsonParseException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import retrofit2.HttpException
import timber.log.Timber
import java.io.IOException

class UnsynchronizedException : IOException("unsynchronizedData")

class SongNetwork(
    private val api: SongApi,
    private val credentials: LibraryCredentials,
    private val gson: Gson,
) {
    private var revision: Long? = null

    suspend fun loadSongs(): List<Song> {
        val response = request { api.getAll() }
        revision = response.revision
        Timber.i("network: loadSongs() -> %d objects, revision %d", response.objects.size, response.revision)
        return response.objects.map(::songOf)
    }

    suspend fun sendSongs(songs: List<Song>): List<Song> {
        val known = revision ?: throw UnsynchronizedException()
        val installationId = withContext(Dispatchers.IO) { credentials.installationId() }
        val body = SyncRequest(songs.map { it.toStorageObject(installationId) })
        val response = request { api.sync(known, body) }
        revision = response.revision
        Timber.i("network: sendSongs(%d songs) -> revision %d", songs.size, response.revision)
        return response.results
            .filter { it.action != "removed" }
            .mapNotNull { it.item }
            .map(::songOf)
    }

    fun forgetRevision() {
        revision = null
    }

    private fun songOf(item: StorageObject): Song {
        return item.toSong() ?: throw IOException("Не удалось разобрать песню ${item.id}")
    }

    private suspend fun <T> request(block: suspend () -> T): T {
        try {
            createTokenIfNeeded()
            return block()
        } catch (e: HttpException) {
            throw errorOf(e)
        } catch (e: JsonParseException) {
            throw IOException(e)
        }
    }

    private suspend fun createTokenIfNeeded() {
        val token = withContext(Dispatchers.IO) { credentials.token() }
        if (token != null) return
        val guest = api.createGuest()
        withContext(Dispatchers.IO) { credentials.saveToken(guest.token) }
        Timber.i("network: guest library created")
    }

    private fun errorOf(e: HttpException): IOException {
        val body = e.response()?.errorBody()?.string()
        val errors = try {
            gson.fromJson(body, ErrorResponse::class.java)?.errors
        } catch (_: JsonParseException) {
            null
        }
        Timber.w("network: HTTP %d %s", e.code(), errors)
        if (e.code() == 400 && errors?.contains("unsynchronizedData") == true) {
            return UnsynchronizedException()
        }
        return IOException("HTTP ${e.code()}")
    }
}
