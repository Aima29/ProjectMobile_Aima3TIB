package com.example.projectmobile_aima3tib.data.model

import com.google.gson.annotations.SerializedName

data class Produk(
    val id: Long,
    @SerializedName("nama_produk")
    val namaProduk: String,
    val deskripsi: String?,
    @SerializedName("gambar_url")
    val gambarUrl: String?,
    val harga: Double?,
    @SerializedName("pelaku_usaha_id")
    val pelakuUsahaId: Long,
    val kategori: String?,
    @SerializedName("created_at")
    val createdAt: String? = null
)