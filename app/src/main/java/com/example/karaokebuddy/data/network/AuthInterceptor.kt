package com.example.karaokebuddy.data.network

import okhttp3.Interceptor
import okhttp3.Response

class AuthInterceptor(private val credentials: LibraryCredentials) : Interceptor {
    override fun intercept(chain: Interceptor.Chain): Response {
        val token = credentials.token() ?: return chain.proceed(chain.request())
        val request = chain.request().newBuilder()
            .header("Authorization", "Bearer $token")
            .build()
        return chain.proceed(request)
    }
}
