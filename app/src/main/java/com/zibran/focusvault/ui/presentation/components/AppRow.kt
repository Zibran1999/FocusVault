package com.zibran.focusvault.ui.presentation.components

import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.core.graphics.drawable.toBitmap
import com.zibran.focusvault.data.model.AppUiModel
import java.util.concurrent.TimeUnit


@Composable
fun AppRow(
    app: AppUiModel,
    tickerNow: Long,
    onSelect: (AppUiModel) -> Unit,
    onToggle: (String, Long) -> Unit,
    onRequestCustom: (AppUiModel) -> Unit
) {
    val now = tickerNow
    val isBlocked = app.blockedUntil > now
    val alphaVal by animateFloatAsState(targetValue = if (isBlocked) 0.5f else 1f)
    val height by animateDpAsState(targetValue = if (isBlocked) 122.dp else 164.dp, animationSpec = tween(300))

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(height)
            .padding(12.dp)
            .alpha(alphaVal)
            .clickable { onSelect(app) }
            .semantics { contentDescription = "${app.label} row" },
        verticalAlignment = Alignment.CenterVertically
    ) {
        // icon
        if (app.icon != null) {
            Image(bitmap = app.icon.toBitmap().asImageBitmap(), contentDescription = "${app.label} icon", modifier = Modifier.size(40.dp))
        } else {
            Box(modifier = Modifier.size(40.dp).background(MaterialTheme.colorScheme.primary))
        }

        Spacer(modifier = Modifier.width(12.dp))

        Column(modifier = Modifier.weight(1f)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(text = app.label, style = MaterialTheme.typography.bodyLarge, maxLines = 1, overflow = TextOverflow.Ellipsis)
                Spacer(modifier = Modifier.width(8.dp))
                CategoryBadge(category = app.category)
            }
            val statusText = if (isBlocked) {
                val remain = app.blockedUntil - now
                formatRemainingDetailed(remain)
            } else "Available"
            Text(text = statusText, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.tertiary)
        }

        Spacer(modifier = Modifier.width(8.dp))

        Column(horizontalAlignment = Alignment.End) {
            // quick apply 1 hour button
            Button(onClick = {
                val until = System.currentTimeMillis() + TimeUnit.HOURS.toMillis(1)
                onToggle(app.packageName, until)
            }) {
                Text("1h")
            }

            Spacer(modifier = Modifier.height(6.dp))

            // toggle (read-only if blocked; user must wait)
            val canToggle = !isBlocked
            Switch(
                checked = isBlocked,
                onCheckedChange = { checkedState ->
                    if (checkedState) {
                        val until = System.currentTimeMillis() + TimeUnit.HOURS.toMillis(1)
                        onToggle(app.packageName, until)
                    } else {
                        if (!canToggle) {
                            // Consider showing a message via onShowMessage
                        } else {
                            onToggle(app.packageName, 0L) // immediate unblock
                        }
                    }
                },
                enabled = true,
                modifier = Modifier.semantics { contentDescription = "Lock toggle for ${app.label}" }
            )

            Spacer(modifier = Modifier.height(4.dp))
            TextButtonInline(onClick = { onRequestCustom(app) })
        }
    }
}

@Composable
private fun TextButtonInline(onClick: () -> Unit) {
    androidx.compose.material3.TextButton(onClick = onClick) {
        Text("Custom", style = MaterialTheme.typography.labelSmall)
    }
}

/** Shows "7h 59m", "45m", or "less than 1m" */
fun formatRemainingDetailed(ms: Long): String {
    if (ms <= 0L) return "Locked"

    // Work with seconds to avoid overflow and keep integer math explicit
    val totalSeconds = ms / 1000L

    val days = totalSeconds / 86_400L                // 24*3600
    val hours = (totalSeconds % 86_400L) / 3600L
    val minutes = (totalSeconds % 3600L) / 60L

    val parts = mutableListOf<String>()
    if (days > 0) {
        parts.add("${days}d")
    }
    if (hours > 0) {
        parts.add("${hours}h")
    }
    if (days == 0L && hours == 0L) { // only show minutes when < 1h
        if (minutes > 0) {
            parts.add("${minutes}m")
        } else {
            parts.add("less than 1m")
        }
    }

    return parts.joinToString(" ")
}


