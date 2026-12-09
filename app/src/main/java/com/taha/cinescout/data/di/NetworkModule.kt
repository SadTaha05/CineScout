// File: app/src/main/java/com/taha/cinescout/data/di/NetworkModule.kt
package com.taha.cinescout.data.di

import com.taha.cinescout.BuildConfig
import com.taha.cinescout.data.remote.TmdbApi
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.concurrent.TimeUnit

/**
 * Module that provides network-related dependencies.
 */
object NetworkModule {

    // Base URL for TMDb API
    private const val BASE_URL = "https://api.themoviedb.org/3/"

    /**
     * Provides an OkHttpClient with logging for debugging.
     */
    fun provideOkHttpClient(): OkHttpClient {
        val loggingInterceptor = HttpLoggingInterceptor().apply {
            // Show request/response details in Logcat (only in debug builds)
            level = if (BuildConfig.DEBUG) {
                HttpLoggingInterceptor.Level.BODY
            } else {
                HttpLoggingInterceptor.Level.NONE
            }
        }

        return OkHttpClient.Builder()
            .addInterceptor(loggingInterceptor)
            .connectTimeout(30, TimeUnit.SECONDS) // Timeout for connection
            .readTimeout(30, TimeUnit.SECONDS)    // Timeout for reading data
            .build()
    }

    /**
     * Provides a Retrofit instance configured for TMDb API.
     */
    fun provideRetrofit(okHttpClient: OkHttpClient): Retrofit {
        return Retrofit.Builder()
            .baseUrl(BASE_URL)
            .client(okHttpClient)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
    }

    /**
     * Provides the TmdbApi service implementation.
     */
    fun provideTmdbApi(retrofit: Retrofit): TmdbApi {
        return retrofit.create(TmdbApi::class.java)
    }
}