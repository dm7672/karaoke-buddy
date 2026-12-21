package com.example.karaokebuddy.di

import android.content.Context
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.karaokebuddy.data.DemoSong
import com.example.karaokebuddy.data.SongRepository
import com.example.karaokebuddy.data.cache.SongCache
import com.example.karaokebuddy.data.network.AuthInterceptor
import com.example.karaokebuddy.data.network.JobApi
import com.example.karaokebuddy.data.network.JobNetwork
import com.example.karaokebuddy.data.network.LibraryCredentials
import com.example.karaokebuddy.data.network.SongApi
import com.example.karaokebuddy.data.network.SongNetwork
import com.example.karaokebuddy.data.storage.FileStorage
import com.example.karaokebuddy.library.LibraryViewModel
import com.google.gson.Gson
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.io.File
import java.time.Instant

class AppGraph(context: Context) {
    private val storage = FileStorage(File(context.filesDir, "songs.json")) { Instant.now() }
    private val cache = SongCache(storage)
    private val credentials = LibraryCredentials(context.filesDir)
    private val gson = Gson()
    private val client = OkHttpClient.Builder()
        .addInterceptor(AuthInterceptor(credentials))
        .build()
    private val retrofit = Retrofit.Builder()
        .baseUrl("https://karaokebuddy.online/v1/")
        .client(client)
        .addConverterFactory(GsonConverterFactory.create(gson))
        .build()
    private val network = SongNetwork(retrofit.create(SongApi::class.java), credentials, gson)
    private val jobs = JobNetwork(retrofit.create(JobApi::class.java), gson)
    private val demo = DemoSong(context.assets, gson)
    private val repository = SongRepository(cache, network, jobs, File(context.filesDir, "karaoke"), demo)
    val libraryViewModelFactory = viewModelFactory {
        initializer { LibraryViewModel(repository) }
    }
}
