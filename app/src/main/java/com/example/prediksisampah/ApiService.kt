package com.example.prediksisampah

// code keempat
import com.google.gson.JsonElement
import retrofit2.http.*

interface ApiService {
    @GET("exec")
    suspend fun ambilData(
        @Query("_page") halaman: Int,
        @Query("_limit") jumlah: Int
    ): JsonElement
}
// code keempat
