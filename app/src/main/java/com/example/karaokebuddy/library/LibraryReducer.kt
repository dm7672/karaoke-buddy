package com.example.karaokebuddy.library

fun reduce(state: LibraryState, action: LibraryUpdate): LibraryState {
    return when (action) {
        is LibraryUpdate.Loaded -> state.copy(loaded = true)
        is LibraryUpdate.Changed -> state.copy(songs = action.songs)
        is LibraryUpdate.LoadFailed -> state.copy(message = "Не удалось открыть библиотеку")
        is LibraryUpdate.SaveFailed -> state.copy(message = "Не удалось сохранить песню")
        is LibraryUpdate.RemoveFailed -> state.copy(message = "Не удалось удалить песню")
        is LibraryUpdate.SyncFailed -> state.copy(message = "Не удалось синхронизировать с сервером")
        is LibraryUpdate.Progress -> state.copy(progress = state.progress + (action.uid to action.percent))
        is LibraryUpdate.KaraokeFailed -> state.copy(message = action.message ?: "Не удалось подготовить караоке")
        is LibraryUpdate.Unavailable -> state.copy(message = "Библиотека недоступна")
        is LibraryUpdate.MessageShown -> state.copy(message = null)
    }
}
