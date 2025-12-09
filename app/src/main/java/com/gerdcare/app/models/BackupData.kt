package com.gerdcare.app.models

import com.gerdcare.app.database.entities.WaterLogEntity

data class BackupData(
    val exportDate: Long = System.currentTimeMillis(),
    val reminders: List<Reminder>,
    val symptomLogs: List<SymptomLog>,
    val waterLogs: List<WaterLogEntity>
)
