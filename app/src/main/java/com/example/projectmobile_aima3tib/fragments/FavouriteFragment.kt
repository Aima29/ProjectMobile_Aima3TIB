package com.example.projectmobile_aima3tib.fragments

import android.os.Bundle
import android.view.View
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.GridLayoutManager
import com.example.projectmobile_aima3tib.FavoritRecyclerAdapter
import com.example.projectmobile_aima3tib.ProdukEkraf
import com.example.projectmobile_aima3tib.R
import com.example.projectmobile_aima3tib.data.AppDatabase
import com.example.projectmobile_aima3tib.databinding.FragmentFavouriteBinding
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class FavouriteFragment : Fragment(R.layout.fragment_favourite) {

    private var _binding: FragmentFavouriteBinding? = null
    private val binding get() = _binding!!

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        _binding = FragmentFavouriteBinding.bind(view)

        binding.rvFavorit.layoutManager =
            GridLayoutManager(requireContext(), 2)
    }

    override fun onResume() {
        super.onResume()
        loadFavorit()
    }

    private fun loadFavorit() {
        viewLifecycleOwner.lifecycleScope.launch {

            val database = AppDatabase.getInstance(requireContext())

            val daftarFavorit = withContext(Dispatchers.IO) {
                database.favoritDao().getAll()
            }

            val dataProduk = daftarFavorit.map { favorit ->
                ProdukEkraf(
                    nama = favorit.nama,
                    deskripsi = favorit.deskripsi,
                    kategori = favorit.kategori,
                    gambarResId = favorit.gambarResId,
                    banyakLike = favorit.banyakLike
                )
            }

            val adapter = FavoritRecyclerAdapter(dataProduk)
            binding.rvFavorit.adapter = adapter

            binding.rvFavorit.visibility =
                if (dataProduk.isEmpty()) View.GONE else View.VISIBLE

            binding.tvFavoritKosong.visibility =
                if (dataProduk.isEmpty()) View.VISIBLE else View.GONE
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
