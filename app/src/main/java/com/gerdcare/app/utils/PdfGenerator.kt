package com.gerdcare.app.utils

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Rect
import android.graphics.pdf.PdfDocument
import com.gerdcare.app.models.DailySummary
import java.io.File
import java.io.FileOutputStream
import java.text.SimpleDateFormat
import java.util.*

class PdfGenerator(private val context: Context) {

    fun generateReport(logs: List<DailySummary>, chartBitmap: Bitmap?): File {
        val document = PdfDocument()
        val pageInfo = PdfDocument.PageInfo.Builder(595, 842, 1).create() // A4 size
        val page = document.startPage(pageInfo)
        val canvas = page.canvas
        val paint = Paint()

        // 1. Title
        paint.color = Color.BLACK
        paint.textSize = 24f
        paint.isFakeBoldText = true
        canvas.drawText("Laporan Harian GERD Care", 50f, 60f, paint)

        // 2. Date
        paint.textSize = 14f
        paint.isFakeBoldText = false
        val dateFormat = SimpleDateFormat("dd MMMM yyyy HH:mm", Locale("id", "ID"))
        val dateStr = dateFormat.format(Date())
        canvas.drawText("Dicetak pada: $dateStr", 50f, 90f, paint)

        // 3. Info Stats
        paint.textSize = 16f
        val avgWater = if (logs.isNotEmpty()) logs.map { it.waterCount }.average() else 0.0
        val avgMood = if (logs.isNotEmpty()) logs.mapNotNull { it.avgSymptomSeverity }.average() else 0.0
        
        canvas.drawText("Ringkasan 7 Hari Terakhir:", 50f, 130f, paint)
        paint.textSize = 14f
        canvas.drawText("• Rata-rata Minum Air: ${String.format("%.1f", avgWater)} gelas/hari", 50f, 155f, paint)
        canvas.drawText("• Rata-rata Tingkat Gejala: ${String.format("%.1f", avgMood)} / 5.0", 50f, 175f, paint)

        var currentY = 220f

        // 4. Draw Chart Image
        if (chartBitmap != null) {
            paint.isFakeBoldText = true
            paint.textSize = 16f
            canvas.drawText("Grafik Tren Kesehatan", 50f, currentY, paint)
            currentY += 20f
            
            // Resize bitmap to fit A4 width nicely (approx 500 width)
            val scaledWidth = 500
            val aspectRatio = chartBitmap.height.toFloat() / chartBitmap.width.toFloat()
            val scaledHeight = (scaledWidth * aspectRatio).toInt()
            
            val scaledBitmap = Bitmap.createScaledBitmap(chartBitmap, scaledWidth, scaledHeight, true)
            canvas.drawBitmap(scaledBitmap, 50f, currentY, null)
            
            currentY += scaledHeight + 40f
        }

        // 5. Draw Table Header
        paint.color = Color.DKGRAY
        paint.style = Paint.Style.STROKE
        paint.strokeWidth = 1f
        
        // Define columns
        val col1 = 50f
        val col2 = 250f
        val col3 = 400f
        val rowHeight = 30f
        
        // Header Text
        paint.style = Paint.Style.FILL
        paint.textSize = 14f
        paint.isFakeBoldText = true
        canvas.drawText("Tanggal", col1 + 10, currentY + 20, paint)
        canvas.drawText("Air (Gelas)", col2 + 10, currentY + 20, paint)
        canvas.drawText("Gejala (Mood)", col3 + 10, currentY + 20, paint)
        
        // Header Line
        paint.style = Paint.Style.STROKE
        canvas.drawRect(col1, currentY, 550f, currentY + rowHeight, paint)
        currentY += rowHeight

        // 6. Draw Table Rows
        paint.isFakeBoldText = false
        paint.textSize = 12f
        
        for (log in logs.take(10)) { // Limit to 10 rows for single page simplicity
            paint.style = Paint.Style.FILL
            canvas.drawText(log.date, col1 + 10, currentY + 20, paint)
            canvas.drawText("${log.waterCount}", col2 + 10, currentY + 20, paint)
            
            val severity = log.avgSymptomSeverity
            val moodText = if (severity != null) String.format("%.1f", severity) else "-"
            canvas.drawText(moodText, col3 + 10, currentY + 20, paint)
            
            paint.style = Paint.Style.STROKE
            canvas.drawRect(col1, currentY, 550f, currentY + rowHeight, paint)
            currentY += rowHeight
        }
        
        // Footer
        paint.style = Paint.Style.FILL
        paint.textSize = 10f
        paint.color = Color.GRAY
        canvas.drawText("Digenerate otomatis oleh Aplikasi GERD Care", 50f, 800f, paint)

        document.finishPage(page)

        // Save File
        val pdfDir = File(context.cacheDir, "reports")
        if (!pdfDir.exists()) pdfDir.mkdirs()
        
        val file = File(pdfDir, "Laporan_GERD_${System.currentTimeMillis()}.pdf")
        
        try {
            document.writeTo(FileOutputStream(file))
        } catch (e: Exception) {
            e.printStackTrace()
        } finally {
            document.close()
        }
        
        return file
    }
}
