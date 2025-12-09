package com.gerdcare.app.models

import android.os.Parcelable
import kotlinx.parcelize.Parcelize

@Parcelize
data class SymptomLog(
    val id: String,
    val timestamp: Long,
    val severity: Int // 1: Great, 2: Good, 3: Okay, 4: Bad, 5: Terrible
) : Parcelable
