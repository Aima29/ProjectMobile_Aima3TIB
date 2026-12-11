package com.example.projectmobile_aima3tib.data

import android.content.Context
import com.example.projectmobile_aima3tib.data.dao.FavoritDao
import com.example.projectmobile_aima3tib.data.entity.FavoritEntity
import org.json.JSONArray
import org.json.JSONObject

class AppDatabase private constructor(private val context: Context) {

    private val prefs = context.getSharedPreferences("room_favorit_db", Context.MODE_PRIVATE)
    private val dao = object : FavoritDao {
        override suspend fun getAll(): List<FavoritEntity> {
            val jsonStr = prefs.getString("favorit_list", "[]") ?: "[]"
            val jsonArray = JSONArray(jsonStr)
            val list = mutableListOf<FavoritEntity>()
            for (i in 0 until jsonArray.length()) {
                val obj = jsonArray.getJSONObject(i)
                list.add(
                    FavoritEntity(
                        id = obj.optInt("id", i + 1),
                        nama = obj.getString("nama"),
                        deskripsi = obj.getString("deskripsi"),
                        kategori = obj.getString("kategori"),
                        gambarResId = obj.getInt("gambarResId"),
                        banyakLike = obj.getString("banyakLike")
                    )
                )
            }
            return list.sortedByDescending { it.id }
        }

        override suspend fun insert(favorit: FavoritEntity) {
            val list = getAll().toMutableList()
            val targetName = favorit.nama.trim()
            if (list.none { it.nama.trim().equals(targetName, ignoreCase = true) }) {
                val newId = (list.maxOfOrNull { it.id } ?: 0) + 1
                val newEntity = favorit.copy(id = newId)
                list.add(0, newEntity)
                saveList(list)
            }
        }

        override suspend fun delete(favorit: FavoritEntity) {
            deleteByNama(favorit.nama)
        }

        override suspend fun getByNama(nama: String): FavoritEntity? {
            val target = nama.trim()
            return getAll().find { it.nama.trim().equals(target, ignoreCase = true) }
        }

        override suspend fun deleteByNama(nama: String) {
            val target = nama.trim()
            val list = getAll().toMutableList()
            list.removeAll { it.nama.trim().equals(target, ignoreCase = true) }
            saveList(list)
        }

        private fun saveList(list: List<FavoritEntity>) {
            val jsonArray = JSONArray()
            for (item in list) {
                val obj = JSONObject().apply {
                    put("id", item.id)
                    put("nama", item.nama)
                    put("deskripsi", item.deskripsi)
                    put("kategori", item.kategori)
                    put("gambarResId", item.gambarResId)
                    put("banyakLike", item.banyakLike)
                }
                jsonArray.put(obj)
            }
            prefs.edit().putString("favorit_list", jsonArray.toString()).apply()
        }
    }

    fun favoritDao(): FavoritDao = dao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getInstance(context: Context): AppDatabase =
            INSTANCE ?: synchronized(this) {
                INSTANCE ?: AppDatabase(context.applicationContext).also { INSTANCE = it }
            }
    }
}
