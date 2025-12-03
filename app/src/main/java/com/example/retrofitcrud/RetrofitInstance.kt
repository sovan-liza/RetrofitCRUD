package com.example.retrofitcrud

import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

object RetrofitInstance {
    private const val BASE_URL = "https://svqemuatqsgvtgmmrfwn.supabase.co/rest/v1/"

    private const val API_KEY = "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9.eyJpc3MiOiJzdXBhYmFzZSIsInJlZiI6InN2cWVtdWF0cXNndnRnbW1yZnduIiwicm9sZSI6ImFub24iLCJpYXQiOjE3NjE5NzUyNjIsImV4cCI6MjA3NzU1MTI2Mn0.NIhOYAOKDmxAhKwhuUaxppg8WNhRoTLmoLZ7WcE1WGI"

    val api: ApiService by lazy {
        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .addConverterFactory(GsonConverterFactory.create())
            .client(
                OkHttpClient.Builder()
                    .addInterceptor { chain ->
                        val request = chain.request().newBuilder()
                            .addHeader("apikey", API_KEY)
                            .addHeader("Authorization", "Bearer $API_KEY")
                            .addHeader("Content-Type", "application/json")
                            .addHeader("Prefer", "return=representation")
                            .build()
                        chain.proceed(request)
                    }
                    .build()
            )
            .build()
            .create(ApiService::class.java)
    }
}