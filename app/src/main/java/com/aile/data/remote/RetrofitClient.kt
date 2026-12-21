package com.aile.data.remote

import com.google.gson.Gson
import com.google.gson.GsonBuilder
import okhttp3.Interceptor
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.concurrent.TimeUnit

object RetrofitClient {

    val retrofit: Retrofit by lazy { createRetrofit() }

    fun createLoggingInterceptor(enableLogging: Boolean): HttpLoggingInterceptor {
        return HttpLoggingInterceptor().apply {
            level = if (enableLogging) {
                HttpLoggingInterceptor.Level.BODY
            } else {
                HttpLoggingInterceptor.Level.NONE
            }
        }
    }

    fun createOkHttpClient(
        config: NetworkConfig = NetworkConfig(),
        interceptors: List<Interceptor> = emptyList(),
    ): OkHttpClient {
        return OkHttpClient.Builder().apply {
            connectTimeout(config.connectTimeoutSeconds, TimeUnit.SECONDS)
            readTimeout(config.readTimeoutSeconds, TimeUnit.SECONDS)
            writeTimeout(config.writeTimeoutSeconds, TimeUnit.SECONDS)
            interceptors.forEach { addInterceptor(it) }
            // Keep logging last so headers added by custom interceptors are included in logs.
            addInterceptor(createLoggingInterceptor(config.enableLogging))
        }.build()
    }

    fun createGson(): Gson = GsonBuilder().create()

    fun createRetrofit(
        config: NetworkConfig = NetworkConfig(),
        okHttpClient: OkHttpClient = createOkHttpClient(config),
        gson: Gson = createGson(),
    ): Retrofit {
        return Retrofit.Builder()
            .baseUrl(config.baseUrl)
            .client(okHttpClient)
            .addConverterFactory(GsonConverterFactory.create(gson))
            .build()
    }

    inline fun <reified T> createService(retrofit: Retrofit = this.retrofit): T {
        return retrofit.create(T::class.java)
    }
}
