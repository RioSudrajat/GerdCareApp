package com.gerdcare.app.models

import androidx.annotation.DrawableRes

data class EducationSection(
    val id: String,
    val title: String,
    @DrawableRes val iconRes: Int,
    val content: List<String>,
    var expanded: Boolean = false
)