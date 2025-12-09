package com.gerdcare.app.database.entities

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.gerdcare.app.models.SymptomLog

@Entity(tableName = "symptom_logs")
data class SymptomLogEntity(
    @PrimaryKey
    val id: String,
    val timestamp: Long,
    val severity: Int
) {
    fun toDomainModel(): SymptomLog {
        return SymptomLog(id, timestamp, severity)
    }

    companion object {
        fun fromDomainModel(log: SymptomLog): SymptomLogEntity {
            return SymptomLogEntity(log.id, log.timestamp, log.severity)
        }
    }
}
