package com.example.projectmobile_aima3tib

import android.os.Bundle
import android.widget.ArrayAdapter
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.lifecycle.lifecycleScope
import com.example.projectmobile_aima3tib.data.api.RetrofitClient
import com.example.projectmobile_aima3tib.databinding.ActivityProdukFormBinding
import kotlinx.coroutines.launch

class ProdukFormActivity : AppCompatActivity() {

    private lateinit var binding: ActivityProdukFormBinding

    private var produkId: Long = -1L

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        binding = ActivityProdukFormBinding.inflate(layoutInflater)
        setContentView(binding.root)

        ViewCompat.setOnApplyWindowInsetsListener(binding.mainLayout) { view, insets ->
            val systemBars = insets.getInsets(
                WindowInsetsCompat.Type.systemBars()
            )

            view.setPadding(
                systemBars.left,
                systemBars.top,
                systemBars.right,
                0
            )

            insets
        }

        binding.toolbar.setNavigationOnClickListener {
            finish()
        }

        val kategori = listOf("Kuliner", "Kriya", "Fashion")

        val adapter = ArrayAdapter(
            this,
            android.R.layout.simple_spinner_item,
            kategori
        )

        adapter.setDropDownViewResource(
            android.R.layout.simple_spinner_dropdown_item
        )

        binding.spKategori.adapter = adapter

        // Periksa apakah form dibuka dalam mode Edit
        produkId = intent.getLongExtra("PRODUK_ID", -1L)

        if (produkId != -1L) {
            tampilkanDataLama(kategori)

            binding.toolbar.title = "Edit Produk"
            binding.btnSimpanProduk.text = "Simpan Perubahan"
        } else {
            binding.toolbar.title = "Tambah Produk"
            binding.btnSimpanProduk.text = "Simpan Produk"
        }

        binding.btnSimpanProduk.setOnClickListener {
            simpanProduk()
        }
    }

    // Mengisi form dengan data produk sebelumnya
    private fun tampilkanDataLama(kategori: List<String>) {

        binding.etNamaProduk.setText(
            intent.getStringExtra("NAMA_PRODUK") ?: ""
        )

        binding.etDeskripsi.setText(
            intent.getStringExtra("DESKRIPSI") ?: ""
        )

        binding.etGambarUrl.setText(
            intent.getStringExtra("GAMBAR_URL") ?: ""
        )

        binding.etHarga.setText(
            intent.getStringExtra("HARGA") ?: ""
        )

        binding.etPelakuUsahaId.setText(
            intent.getStringExtra("PELAKU_USAHA_ID") ?: ""
        )

        val kategoriLama = intent.getStringExtra("KATEGORI") ?: "Kuliner"

        val posisiKategori = kategori.indexOfFirst {
            it.equals(kategoriLama, ignoreCase = true)
        }

        if (posisiKategori >= 0) {
            binding.spKategori.setSelection(posisiKategori)
        }
    }

    private fun simpanProduk() {

        val nama = binding.etNamaProduk.text.toString().trim()
        val deskripsi = binding.etDeskripsi.text.toString().trim()
        val gambarUrl = binding.etGambarUrl.text.toString().trim()
        val harga = binding.etHarga.text.toString().trim()
        val kategori = binding.spKategori.selectedItem.toString()

        val pelakuUsahaId =
            binding.etPelakuUsahaId.text.toString().trim()

        if (
            nama.isBlank() ||
            deskripsi.isBlank() ||
            harga.isBlank() ||
            pelakuUsahaId.isBlank()
        ) {
            Toast.makeText(
                this,
                "Lengkapi data produk terlebih dahulu",
                Toast.LENGTH_SHORT
            ).show()
            return
        }

        val hargaValue = harga.toDoubleOrNull()
        val pelakuIdValue = pelakuUsahaId.toLongOrNull()

        if (hargaValue == null || pelakuIdValue == null) {
            Toast.makeText(
                this,
                "Harga atau ID pelaku usaha tidak valid",
                Toast.LENGTH_SHORT
            ).show()
            return
        }

        val data = mutableMapOf<String, Any>(
            "nama_produk" to nama,
            "deskripsi" to deskripsi,
            "harga" to hargaValue,
            "pelaku_usaha_id" to pelakuIdValue,
            "kategori" to kategori
        )

        if (gambarUrl.isNotBlank()) {
            data["gambar_url"] = gambarUrl
        }

        binding.btnSimpanProduk.isEnabled = false

        lifecycleScope.launch {
            try {

                val response = if (produkId == -1L) {

                    // CREATE: Tambah produk
                    RetrofitClient.produkService.addProduk(
                        RetrofitClient.API_KEY,
                        data
                    )

                } else {

                    // UPDATE: Edit produk
                    RetrofitClient.produkService.editProduk(
                        RetrofitClient.API_KEY,
                        "eq.$produkId",
                        data
                    )
                }

                if (response.isSuccessful) {

                    val pesan = if (produkId == -1L) {
                        "Produk berhasil ditambahkan"
                    } else {
                        "Produk berhasil diperbarui"
                    }

                    Toast.makeText(
                        this@ProdukFormActivity,
                    pesan,
                        Toast.LENGTH_SHORT
                    ).show()

                    finish()

                } else {

                    val errorBody = response.errorBody()?.string()

                    Toast.makeText(
                        this@ProdukFormActivity,
                        "Gagal: ${response.code()}\n$errorBody",
                        Toast.LENGTH_LONG
                    ).show()
                }

            } catch (e: Exception) {

                Toast.makeText(
                    this@ProdukFormActivity,
                    "Koneksi gagal: ${e.message}",
                    Toast.LENGTH_LONG
                ).show()

            } finally {
                binding.btnSimpanProduk.isEnabled = true
            }
        }
    }
}
