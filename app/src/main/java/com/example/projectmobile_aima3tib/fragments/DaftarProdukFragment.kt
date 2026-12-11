package com.example.projectmobile_aima3tib.fragments

import android.content.Intent
import android.os.Bundle
import android.view.View
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import com.example.projectmobile_aima3tib.BaseActivity
import com.example.projectmobile_aima3tib.DetailActivity
import com.example.projectmobile_aima3tib.ProdukEkraf
import com.example.projectmobile_aima3tib.ProdukEkrafAdapter
import com.example.projectmobile_aima3tib.ProdukFormActivity
import com.example.projectmobile_aima3tib.R
import com.example.projectmobile_aima3tib.data.api.RetrofitClient
import com.example.projectmobile_aima3tib.databinding.FragmentDaftarProdukBinding
import kotlinx.coroutines.launch

class DaftarProdukFragment : Fragment(R.layout.fragment_daftar_produk) {

    private var _binding: FragmentDaftarProdukBinding? = null
    private val binding get() = _binding!!

    private var kategori: String = "Kuliner"

    private var adapterProduk: ProdukEkrafAdapter? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        kategori = arguments?.getString("KATEGORI") ?: "Kuliner"
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        _binding = FragmentDaftarProdukBinding.bind(view)

        binding.btnTambahProduk.setOnClickListener {
            val intent = Intent(
                requireContext(),
                ProdukFormActivity::class.java
            )
            startActivity(intent)
        }

        val semuaKarya = mutableListOf(
            ProdukEkraf("Rendang", "Kuliner khas Sumatera Barat", "Kuliner", R.drawable.rendang, "12k Menyukai"),
            ProdukEkraf("Pempek", "Olahan ikan khas Palembang", "Kuliner", R.drawable.pempek, "10k Menyukai"),
            ProdukEkraf("Gulai Ikan Patin", "Kuliner khas Riau", "Kuliner", R.drawable.gulaipatin, "15k Menyukai"),
            ProdukEkraf("Anyaman Rotan", "Kerajinan dari rotan", "Kriya", R.drawable.anyaman, "100k Menyukai"),
            ProdukEkraf("Aksesori Lokal", "Aksesori buatan pengrajin", "Kriya", R.drawable.aksesoris, "120k Menyukai"),
            ProdukEkraf("Ukiran Kayu", "Kerajinan seni ukir", "Kriya", R.drawable.ukirankayu, "10k Menyukai"),
            ProdukEkraf("Batik Fashion", "Busana bermotif batik", "Fashion", R.drawable.bajubatik, "125k Menyukai"),
            ProdukEkraf("Tenun Melayu", "Busana berbahan kain tenun", "Fashion", R.drawable.tenun, "5k Menyukai"),
            ProdukEkraf("Batik", "Karya seni pada kain", "Fashion", R.drawable.batik, "15k Menyukai")
        )

        val dataKarya = semuaKarya
            .filter {
                kategori.equals("SEMUA", ignoreCase = true) ||
                        it.kategori.equals(kategori, ignoreCase = true)
            }
            .toMutableList()

        val gambarUrlByNama = mutableMapOf<String, String>()

        // Menyimpan ID produk dari Supabase
        val produkIdByNama = mutableMapOf<String, Long>()

        binding.tvJudulDaftar.text = "Produk $kategori"

        val adapter = ProdukEkrafAdapter(
            requireContext(),
            dataKarya,
            viewLifecycleOwner,
            gambarUrlByNama,
            produkIdByNama
        )
        adapterProduk = adapter

        binding.listViewKarya.adapter = adapter

        val queryAwal = arguments?.getString("QUERY_AWAL").orEmpty()

        if (queryAwal.isNotBlank()) {
            adapter.filterProduk(queryAwal)
        }

        binding.listViewKarya.setOnItemClickListener { _, _, position, _ ->
            val produk = dataKarya[position]

            val intent = Intent(
                requireContext(),
                DetailActivity::class.java
            )
            intent.putExtra("NAMA_PRODUK", produk.nama)
            intent.putExtra("CATEGORY", produk.kategori)
            startActivity(intent)
        }

        // Mengambil data produk dari Supabase
        viewLifecycleOwner.lifecycleScope.launch {
            try {
                val produkSupabase = RetrofitClient.produkService
                    .getProduk(RetrofitClient.API_KEY)

                produkSupabase.forEach { produk ->

                    val kategoriProduk = produk.kategori ?: ""

                    if (
                        !kategori.equals("SEMUA", ignoreCase = true) &&
                        !kategoriProduk.equals(kategori, ignoreCase = true)
                    ) {
                        return@forEach
                    }

                    // Simpan ID produk Supabase
                    produkIdByNama[produk.namaProduk] = produk.id

                    val index = dataKarya.indexOfFirst {
                        it.nama.equals(produk.namaProduk, ignoreCase = true)
                    }

                    val gambarLokal = if (index >= 0) {
                        dataKarya[index].gambarResId
                    } else {
                        R.drawable.ic_launcher_foreground
                    }

                    val produkBaru = ProdukEkraf(
                        nama = produk.namaProduk,
                        deskripsi = produk.deskripsi ?: "",
                        kategori = kategoriProduk,
                        gambarResId = gambarLokal,
                        banyakLike = "0 Menyukai"
                    )

                    adapter.tambahProdukBaru(produkBaru)

                    if (!produk.gambarUrl.isNullOrBlank()) {
                        gambarUrlByNama[produk.namaProduk] = produk.gambarUrl
                    }
                }

            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    fun cariSemuaProduk(query: String) {
        adapterProduk?.filterProduk(query)

        val kategoriHasil = adapterProduk?.kategoriHasil(query)

        (activity as? BaseActivity)?.updateTabPencarian(kategoriHasil)
    }

    fun ambilKategoriHasil(query: String): String? {
        return adapterProduk?.kategoriHasil(query)
    }

    override fun onDestroyView() {
        super.onDestroyView()
        adapterProduk = null
        _binding = null
    }

    companion object {
        fun newInstance(kategori: String) =
            DaftarProdukFragment().apply {
                arguments = Bundle().apply {
                    putString("KATEGORI", kategori)
                }
            }
    }
}
