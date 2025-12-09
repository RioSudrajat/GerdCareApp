package com.gerdcare.app.models

import androidx.annotation.ColorRes
import androidx.annotation.DrawableRes

data class TipCategory(
    val id: String,
    val title: String,
    val subtitle: String,
    @DrawableRes val iconRes: Int,
    @ColorRes val colorRes: Int,
    val items: List<String>,
    var expanded: Boolean = false
)