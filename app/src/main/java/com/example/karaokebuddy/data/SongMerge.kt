package com.example.karaokebuddy.data

import com.example.karaokebuddy.domain.model.Song

fun mergeSongs(server: List<Song>, local: List<Song>): List<Song> {
    val localByUid = local.associateBy { it.uid }
    val merged = local.filter { !it.isDeleted }.toMutableList()
    for (song in server) {
        val mine = localByUid[song.uid]
        if (mine == null || (mine.isDeleted && mine.changedAt < song.changedAt)) {
            merged.add(song)
        }
    }
    return merged
}
