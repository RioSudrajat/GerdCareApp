package com.gerdcare.app.models

data class DailySummary(
    val date: String,
    val waterCount: Int,
    val avgSymptomSeverity: Float?
)
