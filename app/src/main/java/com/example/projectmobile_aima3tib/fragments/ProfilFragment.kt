package com.example.projectmobile_aima3tib.fragments

import android.content.Intent
import android.os.Bundle
import android.view.View
import androidx.fragment.app.Fragment
import com.example.projectmobile_aima3tib.BaseActivity
import com.example.projectmobile_aima3tib.FaqActivity
import com.example.projectmobile_aima3tib.PengaturanActivity
import com.example.projectmobile_aima3tib.R
import com.example.projectmobile_aima3tib.databinding.FragmentProfilBinding

class ProfilFragment : Fragment(R.layout.fragment_profil) {

    private var _binding: FragmentProfilBinding? = null
    private val binding get() = _binding!!

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        _binding = FragmentProfilBinding.bind(view)

        val preferences = requireContext()
            .getSharedPreferences("user_pref", 0)

        val nama = preferences.getString("username", "Pengguna Ekrafku")
            ?: "Pengguna Ekrafku"

        binding.tvNamaProfil.text = nama
        binding.tvNamaLengkap.text = nama

        binding.btnFaq.setOnClickListener {
            startActivity(Intent(requireContext(), FaqActivity::class.java))
        }

        binding.btnPengaturan.setOnClickListener {
            startActivity(Intent(requireContext(), PengaturanActivity::class.java))
        }

        binding.btnKeluarProfil.setOnClickListener {
            (requireActivity() as BaseActivity).logout()
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
