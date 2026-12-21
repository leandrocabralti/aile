package com.aile.data.remote

import com.aile.BuildConfig

data class NetworkConfig(
    val baseUrl: String = BuildConfig.API_BASE_URL,
    val connectTimeoutSeconds: Long = DEFAULT_TIMEOUT_SECONDS,
    val readTimeoutSeconds: Long = DEFAULT_TIMEOUT_SECONDS,
    val writeTimeoutSeconds: Long = DEFAULT_TIMEOUT_SECONDS,
    val enableLogging: Boolean = BuildConfig.DEBUG,
) {
    init {
        require(baseUrl.isNotBlank()) { "baseUrl must not be blank" }
        require(connectTimeoutSeconds > 0) { "connectTimeoutSeconds must be positive" }
        require(readTimeoutSeconds > 0) { "readTimeoutSeconds must be positive" }
        require(writeTimeoutSeconds > 0) { "writeTimeoutSeconds must be positive" }
    }

    companion object {
        const val DEFAULT_TIMEOUT_SECONDS = 30L
    }
}
