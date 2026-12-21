package com.example.karaokebuddy.data.network

import com.google.gson.annotations.SerializedName
import okhttp3.ResponseBody
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.Header
import retrofit2.http.POST
import retrofit2.http.Path
import retrofit2.http.Streaming
import retrofit2.http.Url

interface JobApi {
    @POST("jobs")
    suspend fun create(@Header("Idempotency-Key") key: String, @Body request: JobRequest): JobResponse

    @GET("jobs/{id}")
    suspend fun job(@Path("id") id: String): JobResponse

    @GET("jobs/{id}/result")
    suspend fun result(@Path("id") id: String): JobResult

    @Streaming
    @GET
    suspend fun download(@Url url: String): ResponseBody
}

data class JobRequest(
    @SerializedName("language") val language: String,
    @SerializedName("source") val source: JobSource,
)

data class JobSource(
    @SerializedName("type") val type: String,
    @SerializedName("value") val value: String,
)

data class JobResponse(
    @SerializedName("id") val id: String,
    @SerializedName("status") val status: String,
    @SerializedName("progress") val progress: Int,
    @SerializedName("message") val message: String,
)

data class JobResult(
    @SerializedName("durationMs") val durationMs: Long,
    @SerializedName("lines") val lines: List<JobLine>,
    @SerializedName("instrumentalUrl") val instrumentalUrl: String,
)

data class JobLine(
    @SerializedName("text") val text: String,
    @SerializedName("startMs") val startMs: Long,
    @SerializedName("words") val words: List<JobWord>,
)

data class JobWord(
    @SerializedName("text") val text: String,
    @SerializedName("startMs") val startMs: Long,
    @SerializedName("endMs") val endMs: Long,
)

data class JobError(
    @SerializedName("error") val error: JobErrorBody?,
)

data class JobErrorBody(
    @SerializedName("message") val message: String,
)
