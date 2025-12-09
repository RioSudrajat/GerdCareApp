package com.gerdcare.app.database.entities

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "water_logs")
data class WaterLogEntity(
    @PrimaryKey
    val date: String, // Format "yyyy-MM-dd"
    val count: Int
)
