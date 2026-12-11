package com.example.projectmobile_aima3tib.data.model

import com.google.gson.annotations.SerializedName

data class PelakuUsaha(
    val id: Long,
    @SerializedName("nama_usaha")
    val namaUsaha: String,
    @SerializedName("nama_pemilik")
    val namaPemilik: String?,
    val alamat: String?,
    @SerializedName("no_wa")
    val noWhatsapp: String?,
    @SerializedName("deskripsi_usaha")
    val deskripsiUsaha: String?,
    @SerializedName("created_at")
    val createdAt: String? = null
)