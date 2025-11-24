package com.zibran.focusvault.ui.presentation.components

import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.zibran.focusvault.data.enums.AppCategory

@Composable
fun CategoryBadge(category: AppCategory) {
    val (bg, text) = when (category) {
       AppCategory.SOCIAL -> MaterialTheme.colorScheme.primary to "Social"
        AppCategory.ECOMMERCE -> Color(0xFFF4C067) to "E-commerce"
        else -> MaterialTheme.colorScheme.surface to "Other"
    }
    Surface(
        tonalElevation = 2.dp,
        shape = RoundedCornerShape(8.dp),
        color = bg.copy(alpha = 0.12f)
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelSmall,
            color = bg,
            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
        )
    }
}
