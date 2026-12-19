package com.example.karaokebuddy.data.network

import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.Header
import retrofit2.http.PATCH
import retrofit2.http.POST

interface SongApi {
    @POST("auth/guest")
    suspend fun createGuest(): GuestResponse

    @GET("objects")
    suspend fun getAll(): ObjectsResponse

    @PATCH("objects")
    suspend fun sync(
        @Header("X-Last-Known-Revision") revision: Long,
        @Body request: SyncRequest,
    ): SyncResponse
}
