package com.gerdcare.app.fragments

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.gerdcare.app.R
import com.gerdcare.app.adapters.TipsAdapter
import com.gerdcare.app.models.TipCategory

class TipsFragment : Fragment() {

    private lateinit var recyclerView: RecyclerView
    private lateinit var adapter: TipsAdapter
    private lateinit var etSearch: android.widget.EditText
    private lateinit var allCategories: List<TipCategory>

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        val view = inflater.inflate(R.layout.fragment_tips, container, false)

        recyclerView = view.findViewById(R.id.recycler_view_tips)
        etSearch = view.findViewById(R.id.et_search_tips)
        
        setupRecyclerView()
        setupSearch()

        return view
    }

    private fun setupRecyclerView() {
        allCategories = getTipCategories()

        adapter = TipsAdapter(allCategories)
        recyclerView.layoutManager = LinearLayoutManager(requireContext())
        recyclerView.adapter = adapter
    }

    private fun setupSearch() {
        etSearch.addTextChangedListener(object : android.text.TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {}
            override fun afterTextChanged(s: android.text.Editable?) {
                filter(s.toString())
            }
        })
    }

    private fun filter(query: String) {
        val filteredList = if (query.isEmpty()) {
            allCategories
        } else {
            val lowercaseQuery = query.lowercase()
            allCategories.filter { category ->
                category.title.lowercase().contains(lowercaseQuery) ||
                category.subtitle.lowercase().contains(lowercaseQuery) ||
                category.items.any { it.lowercase().contains(lowercaseQuery) }
            }
        }
        adapter.updateList(filteredList)
    }

    private fun getTipCategories(): List<TipCategory> {
        return listOf(
            TipCategory(
                id = "diet",
                title = "Pola Makan",
                subtitle = "Tips Pola Makan untuk GERD",
                iconRes = R.drawable.ic_apple,
                colorRes = R.color.green_500,
                items = listOf(
                    "Makan dengan porsi kecil tapi sering (5-6 kali sehari)",
                    "Kunyah makanan dengan perlahan dan tidak terburu-buru",
                    "Hindari makan 2-3 jam sebelum tidur",
                    "Minum air putih yang cukup di antara waktu makan",
                    "Duduk tegak saat makan dan setelah makan",
                    "Hindari berbaring segera setelah makan"
                )
            ),
            TipCategory(
                id = "foods-avoid",
                title = "Makanan yang Dihindari",
                subtitle = "Makanan dan Minuman yang Perlu Dihindari",
                iconRes = R.drawable.ic_cancel,
                colorRes = R.color.red_500,
                items = listOf(
                    "Makanan pedas dan asam",
                    "Makanan berlemak dan gorengan",
                    "Cokelat dan mint",
                    "Tomat dan produk berbasis tomat",
                    "Bawang putih dan bawang bombay",
                    "Minuman berkafein (kopi, teh, soda)",
                    "Minuman berkarbonasi",
                    "Alkohol",
                    "Jeruk dan buah asam lainnya"
                )
            ),
            TipCategory(
                id = "foods-safe",
                title = "Makanan Aman",
                subtitle = "Makanan yang Aman untuk GERD",
                iconRes = R.drawable.ic_check_circle,
                colorRes = R.color.blue_500,
                items = listOf(
                    "Sayuran hijau (bayam, brokoli, kacang hijau)",
                    "Oatmeal dan sereal gandum utuh",
                    "Nasi merah atau nasi putih",
                    "Roti gandum",
                    "Daging tanpa lemak (ayam, ikan)",
                    "Pisang dan melon",
                    "Kentang dan ubi",
                    "Putih telur",
                    "Yogurt rendah lemak"
                )
            ),
            TipCategory(
                id = "lifestyle",
                title = "Gaya Hidup",
                subtitle = "Perubahan Gaya Hidup",
                iconRes = R.drawable.ic_heart,
                colorRes = R.color.purple_500,
                items = listOf(
                    "Jaga berat badan ideal",
                    "Berhenti merokok",
                    "Hindari pakaian yang terlalu ketat",
                    "Kelola stres dengan baik",
                    "Olahraga teratur (hindari setelah makan)",
                    "Hindari membungkuk setelah makan",
                    "Gunakan bantal tambahan saat tidur (tinggikan kepala)"
                )
            ),
            TipCategory(
                id = "sleep",
                title = "Tidur",
                subtitle = "Tips Tidur untuk GERD",
                iconRes = R.drawable.ic_moon,
                colorRes = R.color.indigo_500,
                items = listOf(
                    "Tidur dengan posisi kepala lebih tinggi (15-20 cm)",
                    "Tidur miring ke kiri untuk mengurangi refluks",
                    "Hindari tidur telentang setelah makan",
                    "Gunakan bantal khusus untuk GERD jika perlu",
                    "Jangan makan berat menjelang tidur",
                    "Ciptakan rutinitas tidur yang teratur"
                )
            )
        )
    }
}