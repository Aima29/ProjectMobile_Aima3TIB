package com.example.projectmobile_aima3tib

import android.os.Bundle
import android.widget.ArrayAdapter
import android.widget.ListView
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat

class FaqActivity : AppCompatActivity() {
    private lateinit var listViewFaq: ListView

    private val daftarPertanyaan = listOf(
        "Bagaimana cara mencari produk?",
        "Bagaimana cara melihat detail produk?",
        "Bagaimana cara menyimpan produk ke favorit?",
        "Bagaimana cara menghubungi pelaku usaha?",
        "Bagaimana cara melihat kategori produk?",
        "Apa saja kategori yang tersedia di Ekrafku?"
    )

    private val daftarJawaban = listOf(
        "Gunakan kolom pencarian pada halaman katalog untuk menemukan produk berdasarkan nama atau kata kunci.",

        "Pilih produk yang ingin dilihat, kemudian tekan tombol Lihat Detail untuk melihat informasi produk.",

        "Tekan ikon hati pada produk untuk menyimpannya ke daftar favorit. Produk yang disimpan dapat dilihat melalui menu Favorit.",

        "Buka detail produk, kemudian gunakan tombol hubungi pelaku usaha untuk menghubungi pemilik usaha melalui WhatsApp.",

        "Buka halaman Kategori, kemudian pilih kategori produk yang ingin dilihat.",

        "Ekrafku menyediakan kategori Kuliner, Kriya, dan Fashion."
    )

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_faq)

        findViewById<androidx.cardview.widget.CardView>(
            R.id.btnBackFaq
        ).setOnClickListener {
            finish()
        }

        listViewFaq = findViewById(R.id.listViewFaq)

        val adapter = ArrayAdapter(
            this,
            R.layout.item_faq,
            R.id.tvPertanyaan,
            daftarPertanyaan
        )

        listViewFaq.adapter = adapter

        listViewFaq.setOnItemClickListener { _, _, position, _ ->

            AlertDialog.Builder(this)
                .setTitle(daftarPertanyaan[position])
                .setMessage(daftarJawaban[position])
                .setPositiveButton("Mengerti", null)
                .show()
        }
    }
}