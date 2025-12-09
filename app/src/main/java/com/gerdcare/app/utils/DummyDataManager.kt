package com.gerdcare.app.utils

import android.content.Context
import com.gerdcare.app.models.SymptomLog
import com.gerdcare.app.repository.GerdRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.text.SimpleDateFormat
import java.util.*

class DummyDataManager(private val context: Context, private val repository: GerdRepository) {

    private val PREFS_NAME = "dummy_data_prefs"
    private val KEY_DUMMY_WATER_DATES = "dummy_water_dates"
    private val KEY_DUMMY_SYMPTOM_IDS = "dummy_symptom_ids"

    private fun getPrefs() = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    suspend fun generateSafeDummyData(): String {
        val prefs = getPrefs()
        val dummyWaterEntries = prefs.getStringSet(KEY_DUMMY_WATER_DATES, mutableSetOf())?.toMutableSet() ?: mutableSetOf()
        val dummySymptomIds = prefs.getStringSet(KEY_DUMMY_SYMPTOM_IDS, mutableSetOf())?.toMutableSet() ?: mutableSetOf()

        val calendar = Calendar.getInstance()
        val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
        
        var addedCount = 0
        var updatedCount = 0
        var skippedCount = 0
        
        // Pick a "Theme" for this generation run to ensure variety
        // 0 = Healthy Week (Green) -> Severity 1-2
        // 1 = Bad Week (Red) -> Severity 4-5
        // 2 = Erratic/Mixed (Yellow) -> Severity 1-5
        val mode = (0..2).random()

        withContext(Dispatchers.IO) {
            for (i in 0..6) {
                val dayOffset = -i
                calendar.time = Date()
                calendar.add(Calendar.DAY_OF_YEAR, dayOffset)
                val dateString = sdf.format(calendar.time)

                // 1. Safe Water
                val existingWater = repository.getLast7DaysWaterLogs().find { it.date == dateString }
                
                val prevDummyEntry = dummyWaterEntries.find { it.startsWith("$dateString|") }
                val isPreviouslyDummy = prevDummyEntry != null
                
                var shouldGenerate = false
                var isUpdate = false
                
                if (existingWater == null || existingWater.count == 0) {
                     shouldGenerate = true
                } else if (isPreviouslyDummy) {
                    val prevCount = prevDummyEntry!!.split("|")[1].toInt()
                    if (existingWater.count == prevCount) {
                        shouldGenerate = true
                        isUpdate = true
                    }
                }
                
                if (shouldGenerate) {
                    // Water correlates slightly with mode
                    val waterCount = when (mode) {
                        0 -> (6..10).random() // Healthy -> Good water
                        1 -> (1..5).random()  // Bad -> Bad water
                        else -> (2..9).random()
                    }
                    
                    repository.saveWaterLog(dateString, waterCount)
                    
                    if (prevDummyEntry != null) {
                        dummyWaterEntries.remove(prevDummyEntry)
                    }
                    dummyWaterEntries.add("$dateString|$waterCount")
                    
                    if (isUpdate) updatedCount++ else addedCount++
                } else {
                    skippedCount++
                }

                // 2. Symptoms with Bias
                val severity = when (mode) {
                    0 -> (1..2).random() // Healthy
                    1 -> (4..5).random() // Severe
                    else -> (1..5).random() // Random
                }
                
                val id = UUID.randomUUID().toString()
                val symptomLog = SymptomLog(id = id, severity = severity, timestamp = calendar.timeInMillis)
                repository.addSymptomLog(symptomLog)
                dummySymptomIds.add(id)
            }
        }
        
        prefs.edit()
            .putStringSet(KEY_DUMMY_WATER_DATES, dummyWaterEntries)
            .putStringSet(KEY_DUMMY_SYMPTOM_IDS, dummySymptomIds)
            .apply()
            
        val modeText = when(mode) { 0 -> "Sehat"; 1 -> "Parah"; else -> "Acak" }
        return "Mode: $modeText (+${addedCount + updatedCount}, Asli: $skippedCount)"
    }

    suspend fun clearDummyData(): Int {
        val prefs = getPrefs()
        val dummyWaterEntries = prefs.getStringSet(KEY_DUMMY_WATER_DATES, emptySet()) ?: emptySet()
        val dummySymptomIds = prefs.getStringSet(KEY_DUMMY_SYMPTOM_IDS, emptySet()) ?: emptySet()
        
        var deletedCount = 0

        withContext(Dispatchers.IO) {
            // Delete Water Logs (Smart Check)
            for (entry in dummyWaterEntries) {
                val parts = entry.split("|")
                if (parts.size == 2) {
                    val date = parts[0]
                    val generatedCount = parts[1].toIntOrNull() ?: -1
                    val currentCount = repository.getWaterLog(date)
                    
                    if (currentCount == generatedCount) {
                        repository.deleteWaterLog(date)
                        deletedCount++
                    }
                }
            }

            // Delete Symptom Logs
            for (id in dummySymptomIds) {
                repository.deleteSymptomLog(id)
            }
        }

        prefs.edit().clear().apply()
        return deletedCount
    }
    
    // Developer Tool: Force Clear Last 7 Days (Reset)
    suspend fun forceResetLast7Days() {
        val calendar = Calendar.getInstance()
        val end = calendar.timeInMillis
        calendar.add(Calendar.DAY_OF_YEAR, -7)
        val start = calendar.timeInMillis
        
        withContext(Dispatchers.IO) {
            // 1. Delete Water
            val logs = repository.getLast7DaysWaterLogs()
            for (log in logs) {
                repository.deleteWaterLog(log.date)
            }
            
            // 2. Delete Symptoms (Last 7 days)
            val symptoms = repository.getSymptomLogsByDate(start, end)
            for (log in symptoms) {
                repository.deleteSymptomLog(log.id)
            }
        }
        // Also clear prefs
        getPrefs().edit().clear().apply()
    }
    
    fun hasDummyData(): Boolean {
        val prefs = getPrefs()
        val dates = prefs.getStringSet(KEY_DUMMY_WATER_DATES, emptySet())
        val ids = prefs.getStringSet(KEY_DUMMY_SYMPTOM_IDS, emptySet())
        return !dates.isNullOrEmpty() || !ids.isNullOrEmpty()
    }
}
