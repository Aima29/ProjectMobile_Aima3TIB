package com.example.projectmobile_aima3tib.data.api

import com.example.projectmobile_aima3tib.data.model.Produk
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.Header
import retrofit2.http.Headers
import retrofit2.http.PATCH
import retrofit2.http.POST
import retrofit2.http.Query

interface ProdukApiService {

    @Headers("Accept-Profile: mobile")
    @GET("produk")
    suspend fun getProduk(
        @Header("apikey") apiKey: String,
        @Query("select") columns: String = "*",
        @Query("order") order: String = "id.desc"
    ): List<Produk>

    @Headers("Content-Profile: mobile")
    @POST("produk")
    suspend fun addProduk(
        @Header("apikey") apiKey: String,
        @Body body: Map<String, @JvmSuppressWildcards Any>
    ): Response<Unit>

    @Headers("Content-Profile: mobile")
    @PATCH("produk")
    suspend fun editProduk(
        @Header("apikey") apiKey: String,
        @Query("id") idFilter: String,
        @Body body: Map<String, @JvmSuppressWildcards Any>
    ): Response<Unit>

    @Headers("Content-Profile: mobile")
    @DELETE("produk")
    suspend fun deleteProduk(
        @Header("apikey") apiKey: String,
        @Query("id") idFilter: String
    ): Response<Unit>
}