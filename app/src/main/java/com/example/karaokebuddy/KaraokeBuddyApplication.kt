package com.example.karaokebuddy

import android.app.Application
import com.example.karaokebuddy.di.AppGraph
import com.example.karaokebuddy.library.LibraryRequest
import timber.log.Timber

class KaraokeBuddyApplication : Application() {
    lateinit var graph: AppGraph
        private set

    override fun onCreate() {
        super.onCreate()
        if (BuildConfig.DEBUG) {
            Timber.plant(Timber.DebugTree())
        }
        graph = AppGraph(this)
        graph.libraryStore.send(LibraryRequest.Load)
    }
}
