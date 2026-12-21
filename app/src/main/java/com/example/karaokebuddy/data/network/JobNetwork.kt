package com.example.karaokebuddy.data.network

import com.example.karaokebuddy.domain.model.LyricTiming
import com.example.karaokebuddy.domain.model.Song
import com.google.gson.Gson
import com.google.gson.JsonParseException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext
import retrofit2.HttpException
import timber.log.Timber
import java.io.File
import java.io.IOException
import java.util.UUID
import kotlin.time.Duration.Companion.milliseconds

class JobFailedException(message: String) : IOException(message)

class Karaoke(val lyricsText: String, val lyricTimings: List<LyricTiming>)

class JobNetwork(private val api: JobApi, private val gson: Gson) {
    suspend fun start(song: Song): String {
        val url = song.sourceUrl
        val source = if (url != null) JobSource("url", url.toString()) else JobSource("query", song.name)
        val russian = song.name.any { Character.UnicodeBlock.of(it) == Character.UnicodeBlock.CYRILLIC }
        val body = JobRequest(if (russian) "ru" else "en", source)
        val job = request { api.create(UUID.randomUUID().toString(), body) }
        Timber.i("jobs: started %s", job.id)
        return job.id
    }

    suspend fun await(id: String, onProgress: (Int) -> Unit) {
        while (true) {
            val job = retrying { request { api.job(id) } }
            when (job.status) {
                "succeeded" -> return
                "failed" -> throw JobFailedException(job.message.ifEmpty { "Сервер не смог обработать песню" })
                "canceled" -> throw JobFailedException("Обработка отменена")
            }
            onProgress(job.progress)
            delay(3000)
        }
    }

    suspend fun download(id: String, file: File): Karaoke {
        return retrying { downloadOnce(id, file) }
    }

    private suspend fun downloadOnce(id: String, file: File): Karaoke {
        val result = request { api.result(id) }
        val body = request { api.download(result.instrumentalUrl) }
        withContext(Dispatchers.IO) {
            file.parentFile?.mkdirs()
            val part = File(file.path + ".part")
            if ((file.parentFile?.usableSpace ?: 0) < body.contentLength()) throw JobFailedException("Не хватает места для минуса")
            body.use { input -> part.outputStream().use { input.byteStream().copyTo(it) } }
            if (!part.renameTo(file)) throw JobFailedException("Не удалось сохранить минус")
        }
        Timber.i("jobs: downloaded %s, %d bytes", id, file.length())
        return karaokeOf(result)
    }

    private suspend fun <T> retrying(block: suspend () -> T): T {
        while (true) {
            try {
                return block()
            } catch (e: JobFailedException) {
                throw e
            } catch (_: IOException) {
                delay(3000)
            }
        }
    }

    private suspend fun <T> request(block: suspend () -> T): T {
        try {
            return block()
        } catch (e: HttpException) {
            throw JobFailedException(errorOf(e))
        } catch (e: JsonParseException) {
            throw IOException(e)
        }
    }

    private fun errorOf(e: HttpException): String {
        val body = e.response()?.errorBody()?.string()
        val error = try {
            gson.fromJson(body, JobError::class.java)
        } catch (_: JsonParseException) {
            null
        }
        Timber.w("jobs: HTTP %d %s", e.code(), error?.error?.message)
        return error?.error?.message ?: "Ошибка сервера обработки (${e.code()})"
    }
}

fun karaokeOf(result: JobResult): Karaoke {
    val text = StringBuilder()
    val timings = mutableListOf<LyricTiming>()
    for ((index, line) in result.lines.withIndex()) {
        if (index > 0) text.append('\n')
        val lineStart = text.length
        text.append(line.text)
        if (line.words.isEmpty()) {
            val end = result.lines.getOrNull(index + 1)?.startMs ?: result.durationMs
            timings.add(LyricTiming(lineStart, text.length, line.startMs, (end - line.startMs).milliseconds))
        }
        var cursor = 0
        for (word in line.words) {
            val start = line.text.indexOf(word.text, cursor)
            if (start < 0) continue
            cursor = start + word.text.length
            timings.add(LyricTiming(
                lineStart + start, lineStart + cursor, word.startMs, (word.endMs - word.startMs).milliseconds,
            ))
        }
    }
    return Karaoke(text.toString(), timings)
}
