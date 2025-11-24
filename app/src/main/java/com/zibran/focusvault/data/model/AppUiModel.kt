
package com.zibran.focusvault.data.model

import android.graphics.drawable.Drawable
import com.zibran.focusvault.data.enums.AppCategory

data class AppUiModel(
    val label: String,
    val packageName: String,
    val icon: Drawable?,
    var blockedUntil: Long = 0L,
    val category: AppCategory = AppCategory.OTHER
)
