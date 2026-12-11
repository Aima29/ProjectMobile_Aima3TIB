package com.example.projectmobile_aima3tib.data.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import com.example.projectmobile_aima3tib.data.entity.FavoritEntity

@Dao
interface FavoritDao {

    @Query("SELECT * FROM favorit")
    suspend fun getAll(): List<FavoritEntity>

    @Insert
    suspend fun insert(favorit: FavoritEntity)

    @Delete
    suspend fun delete(favorit: FavoritEntity)

    @Query("SELECT * FROM favorit WHERE nama = :nama LIMIT 1")
    suspend fun getByNama(nama: String): FavoritEntity?

    @Query("DELETE FROM favorit WHERE nama = :nama")
    suspend fun deleteByNama(nama: String)
}
