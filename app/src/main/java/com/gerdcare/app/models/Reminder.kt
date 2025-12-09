package com.gerdcare.app.models

import android.os.Parcelable
import kotlinx.parcelize.Parcelize

@Parcelize
data class Reminder(
    val id: String,
    val name: String,
    val time: String, // Format: HH:mm
    val enabled: Boolean
) : Parcelable

@Parcelize
data class MealLog(
    val id: String,
    val name: String,
    val time: String,
    val completedAt: Long
) : Parcelable