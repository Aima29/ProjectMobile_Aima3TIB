package com.example.projectmobile_aima3tib.data.api

import com.example.projectmobile_aima3tib.data.model.PelakuUsaha
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.Header
import retrofit2.http.Headers
import retrofit2.http.PATCH
import retrofit2.http.POST
import retrofit2.http.Query

interface PelakuUsahaApiService {

    @Headers("Accept-Profile: mobile")
    @GET("pelaku_usaha")
    suspend fun getPelakuUsaha(
        @Header("apikey") apiKey: String,
        @Query("select") columns: String = "*",
        @Query("order") order: String = "id.desc"
    ): List<PelakuUsaha>

    @Headers("Content-Profile: mobile")
    @POST("pelaku_usaha")
    suspend fun addPelakuUsaha(
        @Header("apikey") apiKey: String,
        @Body body: Map<String, Any>
    ): Response<Unit>

    @Headers("Content-Profile: mobile")
    @PATCH("pelaku_usaha")
    suspend fun editPelakuUsaha(
        @Header("apikey") apiKey: String,
        @Query("id") idFilter: String,
        @Body body: Map<String, Any>
    ): Response<Unit>

    @Headers("Content-Profile: mobile")
    @DELETE("pelaku_usaha")
    suspend fun deletePelakuUsaha(
        @Header("apikey") apiKey: String,
        @Query("id") idFilter: String
    ): Response<Unit>
}