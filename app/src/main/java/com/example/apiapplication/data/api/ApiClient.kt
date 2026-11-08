package com.example.apiapplication.data.api

object ApiClient {

    // The Android emulator uses 10.0.2.2 to reach the host machine's
    // localhost, where the dev server (port 3000) is running.
    const val BASE_URL = "http://192.168.0.100:3000/"

    val api: ApiService by lazy {
        retrofit2.Retrofit.Builder()
            .baseUrl(BASE_URL)
            .addConverterFactory(retrofit2.converter.gson.GsonConverterFactory.create())
            .build()
            .create(ApiService::class.java)
    }
}
