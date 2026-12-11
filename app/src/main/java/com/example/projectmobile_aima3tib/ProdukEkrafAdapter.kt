
package com.example.projectmobile_aima3tib

import android.content.Context
import android.content.Intent
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.BaseAdapter
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.lifecycle.LifecycleOwner
import androidx.lifecycle.lifecycleScope
import com.bumptech.glide.Glide
import com.example.projectmobile_aima3tib.data.AppDatabase
import com.example.projectmobile_aima3tib.data.api.RetrofitClient
import com.example.projectmobile_aima3tib.data.entity.FavoritEntity
import com.example.projectmobile_aima3tib.databinding.ItemProdukEkrafBinding
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class ProdukEkrafAdapter(
    private val context: Context,
    private val daftarProduk: MutableList<ProdukEkraf>,
    private val lifecycleOwner: LifecycleOwner,
    private val gambarUrlByNama: Map<String, String> = emptyMap(),
    private val produkIdByNama: Map<String, Long> = emptyMap()
) : BaseAdapter() {

    private val favoritDao =
        AppDatabase.getInstance(context).favoritDao()

    private val statusFavorit = mutableSetOf<String>()
    private val semuaProduk = daftarProduk.toMutableList()

    fun filterProduk(query: String) {
        val hasilFilter = if (query.isBlank()) {
            semuaProduk
        } else {
            semuaProduk.filter { produk ->
                produk.nama.contains(query.trim(), ignoreCase = true) ||
                        produk.deskripsi.contains(query.trim(), ignoreCase = true) ||
                        produk.kategori.contains(query.trim(), ignoreCase = true)
            }

        }

        daftarProduk.clear()
        daftarProduk.addAll(hasilFilter)
        notifyDataSetChanged()
    }

    fun kategoriHasil(query: String): String? {
        val hasil = semuaProduk.filter { produk ->
            produk.nama.contains(query, ignoreCase = true) ||
                    produk.deskripsi.contains(query, ignoreCase = true) ||
                    produk.kategori.contains(query, ignoreCase = true)
        }

        val kategoriDitemukan = hasil
            .map { it.kategori }
            .distinct()

        return if (kategoriDitemukan.size == 1) {
            kategoriDitemukan.first()
        } else {
            null
        }
    }

    fun tambahProdukBaru(produk: ProdukEkraf) {
        val index = semuaProduk.indexOfFirst {
            it.nama.equals(produk.nama, ignoreCase = true)
        }

        if (index >= 0) {
            semuaProduk[index] = produk
        } else {
            semuaProduk.add(produk)
        }

        filterProduk("")
    }

    init {
        lifecycleOwner.lifecycleScope.launch {
            val listFavorit = withContext(Dispatchers.IO) {
                favoritDao.getAll()
            }

            statusFavorit.clear()
            statusFavorit.addAll(listFavorit.map { it.nama })
            notifyDataSetChanged()
        }
    }

    override fun getCount(): Int = daftarProduk.size

    override fun getItem(position: Int): ProdukEkraf =
        daftarProduk[position]

    override fun getItemId(position: Int): Long =
        position.toLong()

    override fun getView(
        position: Int,
        convertView: View?,
        parent: ViewGroup
    ): View {

        val binding = if (convertView == null) {
            ItemProdukEkrafBinding.inflate(
                LayoutInflater.from(context),
                parent,
                false
            )
        } else {
            ItemProdukEkrafBinding.bind(convertView)
        }

        val produk = getItem(position)

        // Cek apakah produk berasal dari Supabase
        val produkId = produkIdByNama[produk.nama]

        if (produkId != null) {
            binding.btnEditProduk.visibility = View.VISIBLE
            binding.btnHapusProduk.visibility = View.VISIBLE
        } else {
            binding.btnEditProduk.visibility = View.GONE
            binding.btnHapusProduk.visibility = View.GONE
        }

        binding.btnEditProduk.setOnClickListener {

            if (produkId == null) return@setOnClickListener

            lifecycleOwner.lifecycleScope.launch {
                try {
                    val semuaProduk = RetrofitClient.produkService
                        .getProduk(RetrofitClient.API_KEY)

                    val dataProduk = semuaProduk.find {
                        it.id == produkId
                    }

                    if (dataProduk != null) {

                        val intent = Intent(
                            context,
                            ProdukFormActivity::class.java
                        )

                        intent.putExtra("PRODUK_ID", dataProduk.id)
                        intent.putExtra("NAMA_PRODUK", dataProduk.namaProduk)
                        intent.putExtra("DESKRIPSI", dataProduk.deskripsi ?: "")
                        intent.putExtra("GAMBAR_URL", dataProduk.gambarUrl ?: "")
                        intent.putExtra("HARGA", dataProduk.harga?.toString() ?: "")
                        intent.putExtra("KATEGORI", dataProduk.kategori ?: "")
                        intent.putExtra(
                            "PELAKU_USAHA_ID",
                            dataProduk.pelakuUsahaId.toString()
                        )

                        context.startActivity(intent)

                    } else {
                        Toast.makeText(
                            context,
                            "Data produk tidak ditemukan",
                            Toast.LENGTH_SHORT
                        ).show()
                    }

                } catch (e: Exception) {
                    Toast.makeText(
                        context,
                        "Gagal mengambil data: ${e.message}",
                        Toast.LENGTH_LONG
                    ).show()
                }
            }
        }

        binding.tvNamaProduk.text = produk.nama
        binding.tvDeskripsiProduk.text = produk.deskripsi

        // Gambar Supabase atau gambar drawable lokal
        val gambarUrl = gambarUrlByNama[produk.nama]

        if (!gambarUrl.isNullOrBlank()) {
            Glide.with(binding.ivGambarProduk)
                .load(gambarUrl)
                .placeholder(produk.gambarResId)
                .error(produk.gambarResId)
                .into(binding.ivGambarProduk)
        } else {
            Glide.with(binding.ivGambarProduk)
                .clear(binding.ivGambarProduk)

            binding.ivGambarProduk.setImageResource(produk.gambarResId)
        }

        // Status favorit
        val isFav = statusFavorit.contains(produk.nama)

        binding.btnFavorit.setImageResource(
            if (isFav) R.drawable.ic_favorite
            else R.drawable.ic_favorite_border
        )

        // Simpan atau hapus favorit
        binding.btnFavorit.setOnClickListener {
            lifecycleOwner.lifecycleScope.launch {

                val currentFav = withContext(Dispatchers.IO) {
                    favoritDao.getByNama(produk.nama)
                }

                if (currentFav == null) {
                    withContext(Dispatchers.IO) {
                        favoritDao.insert(
                            FavoritEntity(
                                nama = produk.nama,
                                deskripsi = produk.deskripsi,
                                kategori = produk.kategori,
                                gambarResId = produk.gambarResId,
                                banyakLike = produk.banyakLike
                            )
                        )
                    }

                    statusFavorit.add(produk.nama)
                } else {
                    withContext(Dispatchers.IO) {
                        favoritDao.deleteByNama(produk.nama)
                    }

                    statusFavorit.remove(produk.nama)
                }

                notifyDataSetChanged()
            }
        }

        // Tombol lihat detail
        binding.btnLihatDetail.setOnClickListener {
            val intent = Intent(context, DetailActivity::class.java)
            intent.putExtra("NAMA_PRODUK", produk.nama)
            intent.putExtra("CATEGORY", produk.kategori)
            context.startActivity(intent)
        }

        // Tombol hapus produk Supabase
        binding.btnHapusProduk.setOnClickListener {

            if (produkId == null) return@setOnClickListener

            AlertDialog.Builder(context)
                .setTitle("Hapus Produk")
                .setMessage("Apakah kamu yakin ingin menghapus ${produk.nama}?")
                .setNegativeButton("Batal", null)
                .setPositiveButton("Hapus") { _, _ ->

                    lifecycleOwner.lifecycleScope.launch {
                        try {
                            val response = RetrofitClient.produkService
                                .deleteProduk(
                                    RetrofitClient.API_KEY,
                                    "eq.$produkId"
                                )


                            if (response.isSuccessful) {

                                // Hapus produk dari database favorit lokal
                                withContext(Dispatchers.IO) {
                                    favoritDao.deleteByNama(produk.nama)
                                }

                                // Perbarui status favorit
                                statusFavorit.remove(produk.nama)

                                // Hapus produk dari daftar tampilan
                                (daftarProduk as? MutableList<ProdukEkraf>)
                                    ?.remove(produk)

                                semuaProduk.remove(produk)
                                notifyDataSetChanged()

                                Toast.makeText(
                                    context,
                                    "Produk berhasil dihapus",
                                    Toast.LENGTH_SHORT
                                ).show()

                            } else {
                                val errorBody = response.errorBody()?.string()

                                Toast.makeText(
                                    context,
                                    "Gagal menghapus: ${response.code()}\n$errorBody",
                                    Toast.LENGTH_LONG
                                ).show()
                            }


                        } catch (e: Exception) {
                            Toast.makeText(
                                context,
                                "Koneksi gagal: ${e.message}",
                                Toast.LENGTH_LONG
                            ).show()
                        }
                    }
                }
                .show()
        }

        return binding.root
    }
}
