package com.example.karaokebuddy.library

import com.example.karaokebuddy.domain.model.Song
import java.util.UUID

sealed class LibraryAction

sealed class LibraryRequest : LibraryAction() {
    object Load : LibraryRequest()
    data class Save(val song: Song) : LibraryRequest()
    data class Remove(val song: Song) : LibraryRequest()
    data class Prepare(val song: Song) : LibraryRequest()
}

sealed class LibraryUpdate : LibraryAction() {
    object Loaded : LibraryUpdate()
    data class Changed(val songs: List<Song>) : LibraryUpdate()
    object LoadFailed : LibraryUpdate()
    object SaveFailed : LibraryUpdate()
    object RemoveFailed : LibraryUpdate()
    object SyncFailed : LibraryUpdate()
    data class Progress(val uid: UUID, val percent: Int) : LibraryUpdate()
    data class KaraokeFailed(val message: String?) : LibraryUpdate()
    object Unavailable : LibraryUpdate()
    object MessageShown : LibraryUpdate()
}
