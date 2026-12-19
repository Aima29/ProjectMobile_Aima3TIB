package com.example.projectmobile_aima3tib

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.app.AppCompatDelegate
import androidx.core.os.LocaleListCompat
import com.example.projectmobile_aima3tib.databinding.ActivityPengaturanBinding

class PengaturanActivity : AppCompatActivity() {

    private lateinit var binding: ActivityPengaturanBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        binding = ActivityPengaturanBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.btnKembali.setOnClickListener {
            finish()
        }

        binding.btnModeTampilan.setOnClickListener {
            tampilkanPilihanTema()
        }

        binding.btnBahasa.setOnClickListener {
            tampilkanPilihanBahasa()
        }
    }

    private fun tampilkanPilihanTema() {
        val pilihan = arrayOf(getString(R.string.terang), getString(R.string.gelap))
        val prefs = getSharedPreferences("user_pref", MODE_PRIVATE)
        val currentMode = prefs.getInt("theme_mode", AppCompatDelegate.MODE_NIGHT_NO)
        val checkedItem = if (currentMode == AppCompatDelegate.MODE_NIGHT_YES) 1 else 0

        AlertDialog.Builder(this)
            .setTitle(R.string.pilih_mode)
            .setSingleChoiceItems(pilihan, checkedItem) { dialog, posisi ->
                val mode = if (posisi == 0) {
                    AppCompatDelegate.MODE_NIGHT_NO
                } else {
                    AppCompatDelegate.MODE_NIGHT_YES
                }

                prefs.edit().putInt("theme_mode", mode).apply()
                AppCompatDelegate.setDefaultNightMode(mode)
                dialog.dismiss()
                recreate()
            }
            .setNegativeButton(R.string.batal, null)
            .show()
    }

    private fun tampilkanPilihanBahasa() {
        val pilihan = arrayOf("Bahasa Indonesia", "English")
        val prefs = getSharedPreferences("user_pref", MODE_PRIVATE)
        val currentLang = prefs.getString("app_language", "id")
        val checkedItem = if (currentLang == "en") 1 else 0

        AlertDialog.Builder(this)
            .setTitle(R.string.pilih_bahasa)
            .setSingleChoiceItems(pilihan, checkedItem) { dialog, posisi ->
                val langTag = if (posisi == 0) "id" else "en"
                val bahasaNama = if (posisi == 0) "Indonesia" else "English"

                prefs.edit().putString("app_language", langTag).apply()
                AppCompatDelegate.setApplicationLocales(LocaleListCompat.forLanguageTags(langTag))

                Toast.makeText(
                    this,
                    "${getString(R.string.bahasa_dipilih)} $bahasaNama",
                    Toast.LENGTH_SHORT
                ).show()

                dialog.dismiss()

                val intent = Intent(this, BaseActivity::class.java).apply {
                    flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
                }
                startActivity(intent)
                finish()
            }
            .setNegativeButton(R.string.batal, null)
            .show()
    }
}
