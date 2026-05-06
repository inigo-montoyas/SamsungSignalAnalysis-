package com.samsung.networkdiag.api

import com.samsung.networkdiag.BuildConfig
import com.samsung.networkdiag.core.AppPreferences
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.concurrent.TimeUnit

class NetworkClient(private val prefs: AppPreferences) {

    val apiService: ApiService by lazy { buildRetrofit().create(ApiService::class.java) }

    private fun buildRetrofit(): Retrofit = Retrofit.Builder()
        .baseUrl(prefs.backendUrl.trimEnd('/') + "/")
        .client(buildOkHttp())
        .addConverterFactory(GsonConverterFactory.create())
        .build()

    private fun buildOkHttp(): OkHttpClient = OkHttpClient.Builder()
        .connectTimeout(15, TimeUnit.SECONDS)
        .readTimeout(30, TimeUnit.SECONDS)
        .writeTimeout(30, TimeUnit.SECONDS)
        .apply {
            if (BuildConfig.DEBUG) {
                addInterceptor(
                    HttpLoggingInterceptor().apply { level = HttpLoggingInterceptor.Level.BODY }
                )
            }
        }
        .build()
}
