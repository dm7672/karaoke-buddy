package com.example.karaokebuddy.data.network

import com.example.karaokebuddy.data.json.json
import com.example.karaokebuddy.data.json.parse
import com.example.karaokebuddy.domain.model.Song
import com.google.gson.JsonParser
import org.json.JSONObject
import java.time.DateTimeException
import java.time.Instant

private val localKeys = listOf("instrumentalPath", "vocalPath", "createdAt", "changedAt", "isDeleted", "jobId")

fun Song.toStorageObject(installationId: String): StorageObject {
    val payload = json
    for (key in localKeys) {
        payload.remove(key)
    }
    return StorageObject(
        id = uid.toString(),
        payload = JsonParser.parseString(payload.toString()),
        createdAt = createdAt.epochSecond,
        changedAt = changedAt.epochSecond,
        lastUpdatedBy = installationId,
    )
}

fun StorageObject.toSong(): Song? {
    if (!payload.isJsonObject) return null
    val song = Song.parse(JSONObject(payload.toString())) ?: return null
    return try {
        song.copy(
            createdAt = Instant.ofEpochSecond(createdAt),
            changedAt = Instant.ofEpochSecond(changedAt),
        )
    } catch (_: DateTimeException) {
        null
    }
}
