package com.gerdcare.app.database.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.gerdcare.app.database.entities.SymptomLogEntity
import com.gerdcare.app.database.entities.WaterLogEntity

@Dao
interface LogDao {
    // Symptom Logs
    @Query("SELECT * FROM symptom_logs ORDER BY timestamp DESC")
    suspend fun getAllSymptomLogs(): List<SymptomLogEntity>

    @Query("SELECT * FROM symptom_logs WHERE timestamp BETWEEN :start AND :end")
    suspend fun getSymptomLogsByDateRange(start: Long, end: Long): List<SymptomLogEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSymptomLog(log: SymptomLogEntity)

    // Water Logs
    @Query("SELECT * FROM water_logs WHERE date = :date")
    suspend fun getWaterLogByDate(date: String): WaterLogEntity?

    @Query("SELECT * FROM water_logs ORDER BY date DESC")
    suspend fun getAllWaterLogs(): List<WaterLogEntity>
    
    @Query("SELECT * FROM water_logs ORDER BY date DESC LIMIT 7")
    suspend fun getLast7DaysWaterLogs(): List<WaterLogEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertWaterLog(log: WaterLogEntity)

    // Deletion for cleanup
    @Query("DELETE FROM water_logs WHERE date = :date")
    suspend fun deleteWaterLogByDate(date: String)

    @Query("DELETE FROM symptom_logs WHERE id = :id")
    suspend fun deleteSymptomLogById(id: String)
}
