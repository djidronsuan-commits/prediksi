package com.example.prediksisampah

//code kesepuluh

import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.concurrent.TimeUnit

object RetrofitClient {
    private val log = HttpLoggingInterceptor().apply {
        // BASIC: hanya mencatat baris permintaan/respons (BODY akan memenuhi Logcat jika datanya ribuan baris)
        level = HttpLoggingInterceptor.Level.BASIC
    }

    // Google Apps Script kadang lambat saat "cold start", jadi timeout dilonggarkan.
    // Redirect (script.google.com -> script.googleusercontent.com) diikuti otomatis oleh OkHttp.
    private val client = OkHttpClient.Builder()
        .addInterceptor(log)
        .connectTimeout(30, TimeUnit.SECONDS)
        .readTimeout(60, TimeUnit.SECONDS)
        .build()

    val api: ApiService = Retrofit.Builder()
        .baseUrl("https://script.google.com/macros/s/AKfycbypc_ogRL_HH72G_TqilwMQ0sX5qLt4k6Ggmmuz_syWRLwq-TJ3kdtdP55L_12aheICyw/")
        .client(client)
        .addConverterFactory(GsonConverterFactory.create())
        .build()
        .create(ApiService::class.java)
}

//code kesepuluh
