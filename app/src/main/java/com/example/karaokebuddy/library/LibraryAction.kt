package com.example.karaokebuddy.library

import com.example.karaokebuddy.domain.model.Song

sealed class LibraryAction

sealed class LibraryRequest : LibraryAction() {
    object Load : LibraryRequest()
    data class Save(val song: Song) : LibraryRequest()
    data class Remove(val song: Song) : LibraryRequest()
}

sealed class LibraryUpdate : LibraryAction() {
    object Loaded : LibraryUpdate()
    data class Changed(val songs: List<Song>) : LibraryUpdate()
    object LoadFailed : LibraryUpdate()
    object SaveFailed : LibraryUpdate()
    object RemoveFailed : LibraryUpdate()
    object RefreshFailed : LibraryUpdate()
    object Unavailable : LibraryUpdate()
    object MessageShown : LibraryUpdate()
}
