package com.example.tugas2pbb.api

import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

object RetrofitClient {

    // PENTING:
    // Jika pakai Emulator Android Studio -> Gunakan "http://10.0.2.2:8000/api/"
    // Jika pakai HP Asli (kabel data) -> Gunakan IP Laptop, misal "http://192.168.1.5:8000/api/"
    //ngrok http --domain=exoergic-uncharacteristically-tressie.ngrok-free.dev 8000 <--- untuk menghidupkan ngrok

    private const val BASE_URL = "https://exoergic-uncharacteristically-tressie.ngrok-free.dev/api/"

    private val client = OkHttpClient.Builder().addInterceptor { chain ->
        val original = chain.request()

        val request = original.newBuilder()
            // 1. Biar Ngrok tidak memblokir
            .header("ngrok-skip-browser-warning", "true")

            // 2. (PENTING) Biar Laravel selalu balas pakai JSON (bukan HTML)
            .header("Accept", "application/json")

            .method(original.method, original.body)
            .build()

        chain.proceed(request)
    }.build()

    val instance: ApiService by lazy {
        val retrofit = Retrofit.Builder()
            .baseUrl(BASE_URL)
            .client(client)
            .addConverterFactory(GsonConverterFactory.create())
            .build()

        retrofit.create(ApiService::class.java)
    }
}