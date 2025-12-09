package com.gerdcare.app.fragments

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.gerdcare.app.R
import com.gerdcare.app.adapters.HistoryAdapter
import com.gerdcare.app.database.AppDatabase
import com.gerdcare.app.database.entities.WaterLogEntity
import com.gerdcare.app.models.DailySummary
import com.gerdcare.app.repository.GerdRepository
import com.github.mikephil.charting.charts.BarChart
import com.github.mikephil.charting.charts.LineChart
import com.github.mikephil.charting.components.XAxis
import com.github.mikephil.charting.data.*
import com.github.mikephil.charting.formatter.IndexAxisValueFormatter
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.*

class HistoryFragment : Fragment() {

    private lateinit var repository: GerdRepository
    private lateinit var adapter: HistoryAdapter
    private lateinit var barChart: BarChart
    private lateinit var lineChart: LineChart
    private lateinit var dummyManager: com.gerdcare.app.utils.DummyDataManager

    private val exportLauncher = registerForActivityResult(androidx.activity.result.contract.ActivityResultContracts.CreateDocument("application/json")) { uri ->
        if (uri != null) {
            exportDataToUri(uri)
        }
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        val view = inflater.inflate(R.layout.fragment_history, container, false)

        val database = AppDatabase.getDatabase(requireContext())
        repository = GerdRepository(database)

        initViews(view)
        loadData()

        return view
    }

    private fun initViews(view: View) {
        val recyclerView = view.findViewById<RecyclerView>(R.id.recycler_history)
        barChart = view.findViewById(R.id.chart_water)
        lineChart = view.findViewById(R.id.chart_mood)
        val btnExport = view.findViewById<View>(R.id.btn_export)
        val btnSimulate = view.findViewById<View>(R.id.btn_simulate)
        val btnPdf = view.findViewById<View>(R.id.btn_pdf)
        val btnClearDummy = view.findViewById<View>(R.id.btn_clear_dummy)

        dummyManager = com.gerdcare.app.utils.DummyDataManager(requireContext(), repository)

        adapter = HistoryAdapter()
        recyclerView.layoutManager = LinearLayoutManager(requireContext())
        recyclerView.adapter = adapter

        setupWaterChartStyle()
        setupMoodChartStyle()
        
        btnExport.setOnClickListener {
            val fileName = "gerdcare_backup_${System.currentTimeMillis()}.json"
            exportLauncher.launch(fileName)
        }

        btnSimulate.setOnClickListener {
            lifecycleScope.launch {
                val result = dummyManager.generateSafeDummyData()
                android.widget.Toast.makeText(requireContext(), result, android.widget.Toast.LENGTH_LONG).show()
                loadData()
            }
        }
        
        btnClearDummy.setOnClickListener {
             lifecycleScope.launch {
                val count = dummyManager.clearDummyData()
                android.widget.Toast.makeText(requireContext(), "Dibersihkan: $count item dummy.", android.widget.Toast.LENGTH_SHORT).show()
                loadData()
            }
        }
        
        btnClearDummy.setOnLongClickListener {
            // Force Reset for dev/testing
            lifecycleScope.launch {
                dummyManager.forceResetLast7Days()
                android.widget.Toast.makeText(requireContext(), "RESET TOTAL: Semua data 7 hari dihapus!", android.widget.Toast.LENGTH_SHORT).show()
                loadData()
            }
            true
        }
        
        btnPdf.setOnClickListener {
            exportToPdf()
        }
        
        // Check dummy status
        updateDummyButtonState(btnClearDummy)
    }
    
    private fun updateDummyButtonState(btn: View) {
        if (dummyManager.hasDummyData()) {
            btn.visibility = View.VISIBLE
        } else {
            btn.visibility = View.GONE
        }
    }
    
    // ... exportToPdf ...

    // Remove old generateDummyData() method entirely.
    // ...

    
    private fun exportToPdf() {
         lifecycleScope.launch(kotlinx.coroutines.Dispatchers.IO) {
            try {
                // 1. Snapshot Charts
                // Note: getChartBitmap must be called on Main Thread or ensure view is drawn.
                // Since this is IO, let's switch to Main for snapshot.
                val bitmap = kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.Main) {
                    if (barChart.data != null && barChart.data.entryCount > 0) {
                        barChart.chartBitmap
                    } else {
                        null
                    }
                }
                
                // 2. Get Data
                // Ideally filtering for the same period as the chart
                // For simplicity, we grab the items currently in the adapter or re-query
                val logs = repository.getLast7DaysWaterLogs() // Re-fetching raw for now or use the summary list
                val symptomLogs = repository.getAllSymptomLogs()
                
                // Re-aggregate strictly for stats (reuse logic or refactor, copying here for speed)
                val symptomMap = symptomLogs
                    .groupBy { formatDateKey(it.timestamp) }
                    .mapValues { entry -> entry.value.map { it.severity }.average().toFloat() }
                
                 val allDates = (logs.map { it.date } + symptomMap.keys).distinct().sortedDescending()
                 val waterMap = logs.associate { it.date to it.count }
                 
                 val summaryList = allDates.map { date ->
                    DailySummary(
                        date = formatDate(date),
                        waterCount = waterMap[date] ?: 0,
                        avgSymptomSeverity = symptomMap[date]
                    )
                }

                // 3. Generate
                val generator = com.gerdcare.app.utils.PdfGenerator(requireContext())
                val pdfFile = generator.generateReport(summaryList, bitmap)

                // 4. Open Intent
                kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.Main) {
                    openPdfFile(pdfFile)
                }

            } catch (e: Exception) {
                kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.Main) {
                     android.widget.Toast.makeText(requireContext(), "Gagal membuat PDF: ${e.message}", android.widget.Toast.LENGTH_SHORT).show()
                }
            }
         }
    }
    
    private fun openPdfFile(file: java.io.File) {
        val uri = androidx.core.content.FileProvider.getUriForFile(
            requireContext(),
            "${requireContext().packageName}.fileprovider",
            file
        )
        
        val intent = android.content.Intent(android.content.Intent.ACTION_VIEW)
        intent.setDataAndType(uri, "application/pdf")
        intent.addFlags(android.content.Intent.FLAG_GRANT_READ_URI_PERMISSION)
        
        try {
            startActivity(intent)
        } catch (e: android.content.ActivityNotFoundException) {
             android.widget.Toast.makeText(requireContext(), "Tidak ada aplikasi pembuka PDF ditemukan", android.widget.Toast.LENGTH_SHORT).show()
        }
    }



    private fun exportDataToUri(uri: android.net.Uri) {
        lifecycleScope.launch(kotlinx.coroutines.Dispatchers.IO) {
            try {
                // 1. Gather Data
                val reminders = repository.getAllReminders()
                val symptomLogs = repository.getAllSymptomLogs()
                val waterLogs = repository.getAllWaterLogs()

                val backup = com.gerdcare.app.models.BackupData(
                    reminders = reminders,
                    symptomLogs = symptomLogs,
                    waterLogs = waterLogs
                )

                // 2. Serialize
                val gson = com.google.gson.GsonBuilder().setPrettyPrinting().create()
                val json = gson.toJson(backup)

                // 3. Write
                requireContext().contentResolver.openOutputStream(uri)?.use { outputStream ->
                    outputStream.write(json.toByteArray())
                }

                // 4. Notify
                kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.Main) {
                    android.widget.Toast.makeText(requireContext(), "Backup Berhasil!", android.widget.Toast.LENGTH_LONG).show()
                }

            } catch (e: Exception) {
                kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.Main) {
                    android.widget.Toast.makeText(requireContext(), "Backup Gagal: ${e.message}", android.widget.Toast.LENGTH_LONG).show()
                }
            }
        }
    }

    private fun setupWaterChartStyle() {
        barChart.description.isEnabled = false
        barChart.setDrawGridBackground(false)
        barChart.axisRight.isEnabled = false
        barChart.legend.isEnabled = false
        
        val xAxis = barChart.xAxis
        xAxis.position = XAxis.XAxisPosition.BOTTOM
        xAxis.setDrawGridLines(false)
        xAxis.granularity = 1f
        
        barChart.axisLeft.axisMinimum = 0f
        barChart.axisLeft.granularity = 1f
    }

    private fun setupMoodChartStyle() {
        lineChart.description.isEnabled = false
        lineChart.setDrawGridBackground(false)
        lineChart.axisRight.isEnabled = false
        lineChart.legend.isEnabled = false

        val xAxis = lineChart.xAxis
        xAxis.position = XAxis.XAxisPosition.BOTTOM
        xAxis.setDrawGridLines(false)
        xAxis.granularity = 1f

        val axisLeft = lineChart.axisLeft
        axisLeft.axisMinimum = 1f
        axisLeft.axisMaximum = 5f // 1 (Best) to 5 (Worst)
        axisLeft.granularity = 1f
        axisLeft.setLabelCount(5, true)
        // Invert so 1 is top? No, usually 5 (high severity) is top.
        // Or 1 (Great) is top?
        // Let's stick to standard graph: Higher value = Higher severity (Worse).
    }

    private fun loadData() {
        lifecycleScope.launch {
            // 1. Get raw data
            val waterLogs = repository.getLast7DaysWaterLogs()
            val symptomLogs = repository.getAllSymptomLogs()

            // 2. Aggregate Symptom Logs by Date
            // Map<DateString, AverageSeverity>
            val symptomMap = symptomLogs
                .groupBy { formatDateKey(it.timestamp) }
                .mapValues { entry ->
                    entry.value.map { it.severity }.average().toFloat()
                }

            // 3. Update Charts
            updateWaterChart(waterLogs)
            updateMoodChart(symptomMap)

            // 4. Aggregate for List
            // Collect all unique dates from both sources
            val allDates = (waterLogs.map { it.date } + symptomMap.keys).distinct().sortedDescending()
            
            // Map Water logs to Map for easy lookup
            val waterMap = waterLogs.associate { it.date to it.count }

            val summaryList = allDates.map { date ->
                DailySummary(
                    date = formatDate(date),
                    waterCount = waterMap[date] ?: 0,
                    avgSymptomSeverity = symptomMap[date]
                )
            }
            adapter.submitList(summaryList)
            
            // 5. Generate AI Insight
            updateInsight(summaryList)
            
            // 6. Update Dummy Button
            view?.findViewById<View>(R.id.btn_clear_dummy)?.let { updateDummyButtonState(it) }
        }
    }
    
    private fun updateInsight(logs: List<DailySummary>) {
        val engine = com.gerdcare.app.utils.InsightEngine()
        val insight = engine.analyze(logs)
        
        val tvTitle = view?.findViewById<android.widget.TextView>(R.id.tv_insight_title)
        val tvMessage = view?.findViewById<android.widget.TextView>(R.id.tv_insight_message)
        val imgIcon = view?.findViewById<android.widget.ImageView>(R.id.img_insight_icon)
        val cardInsight = view?.findViewById<androidx.cardview.widget.CardView>(R.id.card_insight)
        
        tvTitle?.text = insight.title
        tvMessage?.text = insight.message
        
        val (colorRes, bgRes, iconRes) = when (insight.type) {
            com.gerdcare.app.models.InsightType.POSITIVE -> Triple(R.color.green_700, R.color.green_50, R.drawable.ic_mood_great)
            com.gerdcare.app.models.InsightType.WARNING -> Triple(R.color.orange_500, R.color.blue_50, R.drawable.ic_mood_bad) // reusing blue_50 for warning bg for now or define orange_50
            com.gerdcare.app.models.InsightType.TIP -> Triple(R.color.blue_700, R.color.blue_50, R.drawable.ic_auto_fix)
        }
        
        tvTitle?.setTextColor(requireContext().getColor(colorRes))
        imgIcon?.setColorFilter(requireContext().getColor(colorRes))
        imgIcon?.setImageResource(iconRes)
        cardInsight?.setCardBackgroundColor(requireContext().getColor(bgRes))
    }

    private fun updateWaterChart(logs: List<WaterLogEntity>) {
        val sortedLogs = logs.sortedBy { it.date }
        
        val entries = ArrayList<BarEntry>()
        val labels = ArrayList<String>()

        sortedLogs.forEachIndexed { index, log ->
            entries.add(BarEntry(index.toFloat(), log.count.toFloat()))
            labels.add(formatDateShort(log.date))
        }

        val dataSet = BarDataSet(entries, "Water")
        dataSet.color = requireContext().getColor(R.color.sky_500)
        dataSet.valueTextSize = 12f

        val data = BarData(dataSet)
        data.barWidth = 0.5f

        barChart.data = data
        barChart.xAxis.valueFormatter = IndexAxisValueFormatter(labels)
        barChart.invalidate()
    }

    private fun updateMoodChart(symptomMap: Map<String, Float>) {
        // Sort by date (ascending)
        val sortedEntries = symptomMap.entries.sortedBy { it.key }
        
        val entries = ArrayList<Entry>()
        val labels = ArrayList<String>()

        sortedEntries.forEachIndexed { index, entry ->
            entries.add(Entry(index.toFloat(), entry.value))
            labels.add(formatDateShort(entry.key))
        }

        if (entries.isEmpty()) return

        val dataSet = LineDataSet(entries, "Mood")
        dataSet.color = requireContext().getColor(R.color.orange_500)
        dataSet.setCircleColor(requireContext().getColor(R.color.orange_500))
        dataSet.lineWidth = 2f
        dataSet.circleRadius = 4f
        dataSet.setDrawValues(false)
        dataSet.mode = LineDataSet.Mode.CUBIC_BEZIER

        val data = LineData(dataSet)
        lineChart.data = data
        lineChart.xAxis.valueFormatter = IndexAxisValueFormatter(labels)
        lineChart.invalidate()
    }

    private fun formatDateKey(timestamp: Long): String {
        val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
        return sdf.format(Date(timestamp))
    }

    private fun formatDate(dateString: String): String {
        return try {
            val inputFormat = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
            val outputFormat = SimpleDateFormat("EEEE, dd MMM", Locale("id", "ID"))
            val date = inputFormat.parse(dateString)
            outputFormat.format(date ?: Date())
        } catch (e: Exception) {
            dateString
        }
    }

    private fun formatDateShort(dateString: String): String {
        return try {
            val inputFormat = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
            val outputFormat = SimpleDateFormat("dd/MM", Locale.getDefault())
            val date = inputFormat.parse(dateString)
            outputFormat.format(date ?: Date())
        } catch (e: Exception) {
            dateString.takeLast(5)
        }
    }
}
