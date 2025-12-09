package com.gerdcare.app.models

enum class InsightType {
    POSITIVE, // Green/Gold
    WARNING,  // Orange/Red
    TIP       // Blue
}

data class Insight(
    val title: String,
    val message: String,
    val type: InsightType
)
