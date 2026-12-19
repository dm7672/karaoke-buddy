package com.example.karaokebuddy.data.network

import java.io.File
import java.util.UUID

class LibraryCredentials(directory: File) {
    private val tokenFile = File(directory, "library_token")
    private val installationFile = File(directory, "installation_id")
    private var token: String? = null

    fun token(): String? {
        synchronized(this) {
            if (token == null && tokenFile.exists()) {
                token = tokenFile.readText()
            }
            return token
        }
    }

    fun saveToken(value: String) {
        synchronized(this) {
            tokenFile.writeText(value)
            token = value
        }
    }

    fun installationId(): String {
        synchronized(this) {
            if (!installationFile.exists()) {
                installationFile.writeText(UUID.randomUUID().toString())
            }
            return installationFile.readText()
        }
    }
}
