package com.example.projectmobile_aima3tib.data.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "favorit")
data class FavoritEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val nama: String,
    val deskripsi: String,
    val kategori: String,
    val gambarResId: Int,
    val banyakLike: String
)