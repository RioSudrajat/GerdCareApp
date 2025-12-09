package com.gerdcare.app.utils

import com.gerdcare.app.models.DailySummary
import com.gerdcare.app.models.Insight
import com.gerdcare.app.models.InsightType

class InsightEngine {

    fun analyze(logs: List<DailySummary>): Insight {
        if (logs.isEmpty()) {
            return Insight(
                "Mulai Perjalananmu!",
                "Yuk mulai catat air minum dan gejala hari ini agar aku bisa kasih rekomendasi.",
                InsightType.TIP
            )
        }

        val recentLogs = logs.take(7) // Focus on last week
        
        // 1. Check Hydration (Critical)
        val totalWater = recentLogs.sumOf { it.waterCount }
        val avgWater = if (recentLogs.isNotEmpty()) totalWater / recentLogs.size.toFloat() else 0f
        
        if (avgWater < 5) {
            return Insight(
                "Kurang Minum Air",
                "Rata-rata minummu cuma ${String.format("%.1f", avgWater)} gelas/hari. Asam lambung butuh dibilas air. Yuk targetkan 8 gelas!",
                InsightType.WARNING
            )
        }

        // 2. Check Symptoms Severity
        val severeDays = recentLogs.count { (it.avgSymptomSeverity ?: 0f) >= 4f }
        
        // High Severity Warning
        if (severeDays >= 2) {
             return Insight(
                "Waspada GERD",
                "Kamu mengalami gejala berat $severeDays kali minggu ini. Hindari makan pedas, kopi, dan makan malam terlalu larut.",
                InsightType.WARNING
            )
        }
        
        // 3. Fluctuation Check (New) - erratic symptoms
        val erratic = recentLogs.zipWithNext().count { (current, next) ->
           kotlin.math.abs((current.avgSymptomSeverity ?: 0f) - (next.avgSymptomSeverity ?: 0f)) >= 2f
        }
        
        if (erratic >= 2) {
             return Insight(
                "Pola Tidak Stabil",
                "Gejalamu naik turun drastis minggu ini. Coba perhatikan pemicu stres atau waktu makan yang tidak teratur.",
                InsightType.TIP
            )
        }

        // 4. Positive Streak (Healthy Mood)
        val healthyStreak = logs.takeWhile { (it.avgSymptomSeverity ?: 0f) <= 2f }.size
        if (healthyStreak >= 3) {
            return Insight(
                "Kerja Bagus!",
                "Gejala GERD kamu terkendali selama $healthyStreak hari berturut-turut. Pertahankan gaya hidup sehatmu!",
                InsightType.POSITIVE
            )
        }
        
        // 5. Moderate Severity TIP
        val avgSeverity = recentLogs.map { it.avgSymptomSeverity ?: 0f }.filter { it > 0 }.average().toFloat()
        if (avgSeverity > 2.5f && avgSeverity < 4f) {
            return Insight(
                "Tips Harian",
                "Kondisimu cukup stabil tapi belum optimal. Coba tidur dengan bantal lebih tinggi malam ini.",
                InsightType.TIP
            )
        }
        
        // 6. Default Positive
        return Insight(
            "Tetap Semangat",
            "Terima kasih sudah rajin mencatat! Konsistensi adalah kunci kesembuhan GERD.",
            InsightType.POSITIVE
        )
    }
}
