package com.example.projectmobile_aima3tib.data.api

import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

object RetrofitClient {

    private const val BASE_URL =
        "https://oygtkseppmrlmxpzvxrv.supabase.co/rest/v1/"

    const val API_KEY = "sb_publishable_50haCrK6rD1oXlMqI5y4yA_Z3DRGWg2"

    private val retrofit: Retrofit by lazy {
        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
    }

    val produkService: ProdukApiService by lazy {
        retrofit.create(ProdukApiService::class.java)
    }

    val pelakuUsahaService: PelakuUsahaApiService by lazy {
        retrofit.create(PelakuUsahaApiService::class.java)
    }
}