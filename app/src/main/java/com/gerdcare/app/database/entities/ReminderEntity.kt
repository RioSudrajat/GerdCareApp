package com.gerdcare.app.database.entities

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.gerdcare.app.models.Reminder

@Entity(tableName = "reminders")
data class ReminderEntity(
    @PrimaryKey
    val id: String,
    val name: String,
    val time: String,
    val enabled: Boolean
) {
    fun toDomainModel(): Reminder {
        return Reminder(id, name, time, enabled)
    }

    companion object {
        fun fromDomainModel(reminder: Reminder): ReminderEntity {
            return ReminderEntity(reminder.id, reminder.name, reminder.time, reminder.enabled)
        }
    }
}
