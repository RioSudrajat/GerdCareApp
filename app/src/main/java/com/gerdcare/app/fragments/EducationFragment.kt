package com.gerdcare.app.fragments

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.gerdcare.app.R
import com.gerdcare.app.adapters.EducationAdapter
import com.gerdcare.app.models.EducationSection

class EducationFragment : Fragment() {

    private lateinit var recyclerView: RecyclerView
    private lateinit var adapter: EducationAdapter
    private lateinit var etSearch: android.widget.EditText
    private lateinit var allSections: List<EducationSection>

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        val view = inflater.inflate(R.layout.fragment_education, container, false)

        recyclerView = view.findViewById(R.id.recycler_view_education)
        etSearch = view.findViewById(R.id.et_search_education)
        
        setupRecyclerView()
        setupSearch()

        return view
    }

    private fun setupRecyclerView() {
        allSections = getEducationSections()

        adapter = EducationAdapter(allSections)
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
            allSections
        } else {
            val lowercaseQuery = query.lowercase()
            allSections.filter { section ->
                section.title.lowercase().contains(lowercaseQuery) ||
                section.content.any { it.lowercase().contains(lowercaseQuery) }
            }
        }
        adapter.updateList(filteredList)
    }

    private fun getEducationSections(): List<EducationSection> {
        return listOf(
            EducationSection(
                id = "what-is",
                title = "Apa itu GERD?",
                iconRes = R.drawable.ic_info,
                content = listOf(
                    "GERD (Gastroesophageal Reflux Disease) adalah kondisi kronis di mana asam lambung mengalir kembali ke kerongkongan.",
                    "Hal ini terjadi ketika sfingter esofagus bagian bawah (LES) melemah atau rileks secara tidak normal.",
                    "GERD dapat menyebabkan iritasi pada lapisan kerongkongan dan menimbulkan berbagai gejala yang tidak nyaman."
                ),
                expanded = true
            ),
            EducationSection(
                id = "symptoms",
                title = "Gejala GERD",
                iconRes = R.drawable.ic_warning,
                content = listOf(
                    "Heartburn: sensasi terbakar di dada, terutama setelah makan",
                    "Regurgitasi: asam atau makanan kembali ke mulut",
                    "Kesulitan menelan (disfagia)",
                    "Batuk kering yang berlangsung lama",
                    "Suara serak atau sakit tenggorokan",
                    "Sensasi ada benjolan di tenggorokan",
                    "Gangguan tidur akibat gejala yang muncul di malam hari"
                ),
                expanded = false
            ),
            EducationSection(
                id = "causes",
                title = "Penyebab dan Faktor Risiko",
                iconRes = R.drawable.ic_activity,
                content = listOf(
                    "Obesitas atau kelebihan berat badan",
                    "Hernia hiatus",
                    "Kehamilan",
                    "Merokok",
                    "Konsumsi makanan tertentu (pedas, asam, berlemak)",
                    "Konsumsi alkohol dan kafein berlebihan",
                    "Makan terlalu banyak atau terlalu cepat",
                    "Berbaring atau tidur segera setelah makan",
                    "Penggunaan obat-obatan tertentu"
                ),
                expanded = false
            ),
            EducationSection(
                id = "treatment",
                title = "Penanganan GERD",
                iconRes = R.drawable.ic_pill,
                content = listOf(
                    "Perubahan gaya hidup: menjaga berat badan ideal, hindari makanan pemicu",
                    "Makan dengan porsi kecil tapi sering",
                    "Hindari berbaring 2-3 jam setelah makan",
                    "Tinggikan kepala saat tidur (15-20 cm)",
                    "Obat antasida untuk meredakan gejala ringan",
                    "Obat H2 blocker untuk mengurangi produksi asam",
                    "Proton pump inhibitors (PPI) untuk kasus yang lebih parah",
                    "Konsultasi dengan dokter untuk penanganan yang tepat"
                ),
                expanded = false
            )
        )
    }
}