package com.zibran.focusvault.ui.presentation.details

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.AssistChip
import androidx.compose.material3.AssistChipDefaults
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.zibran.focusvault.data.model.AppUiModel
import com.zibran.focusvault.ui.presentation.components.formatRemainingDetailed
import java.util.concurrent.TimeUnit

/**
 * AppDetailScreen only *selects* a duration and reports it via onSelectDuration.
 * onConfirm should be called by the caller when the user presses Done.
 */
@Composable
fun AppDetailScreen(
    app: AppUiModel,
    preselectedUntil: Long = 0L, // allows showing existing selection if any
    onSelectDuration: (selectedUntilMillis: Long) -> Unit,
    onClearSelection: () -> Unit
) {
    // local selection state (epoch millis). 0 = no selection
    var selectedUntil by remember { mutableLongStateOf(preselectedUntil) }

    // Update parent whenever selectedUntil changes
    LaunchedEffect(selectedUntil) {
        onSelectDuration(selectedUntil)
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        Text(text = app.label, style = MaterialTheme.typography.headlineLarge)
        Spacer(modifier = Modifier.height(8.dp))
        Text(text = "Package: ${app.packageName}", style = MaterialTheme.typography.bodyMedium)
        Spacer(modifier = Modifier.height(16.dp))

        Text("Quick durations", style = MaterialTheme.typography.headlineMedium)
        Spacer(modifier = Modifier.height(8.dp))

        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            DurationChip(
                label = "1 hour",
                isSelected = selectedUntil > System.currentTimeMillis() && selectedUntil - System.currentTimeMillis() in 1..TimeUnit.HOURS.toMillis(
                    1
                )
            ) {
                selectedUntil = System.currentTimeMillis() + TimeUnit.HOURS.toMillis(1)
            }
            DurationChip(
                label = "8 hours",
                isSelected = selectedUntil > System.currentTimeMillis() && selectedUntil - System.currentTimeMillis() in (TimeUnit.HOURS.toMillis(
                    7
                ) + 1)..TimeUnit.HOURS.toMillis(8)
            ) {
                selectedUntil = System.currentTimeMillis() + TimeUnit.HOURS.toMillis(8)
            }
            DurationChip(
                label = "24 hours",
                isSelected = selectedUntil > System.currentTimeMillis() && selectedUntil - System.currentTimeMillis() in (TimeUnit.HOURS.toMillis(
                    23
                ) + 1)..TimeUnit.HOURS.toMillis(24)
            ) {
                selectedUntil = System.currentTimeMillis() + TimeUnit.HOURS.toMillis(24)
            }
            DurationChip(
                label = "3 days",
                isSelected = selectedUntil > System.currentTimeMillis() && selectedUntil - System.currentTimeMillis() in (TimeUnit.DAYS.toMillis(
                    2
                ) + 1)..TimeUnit.DAYS.toMillis(3)
            ) {
                selectedUntil = System.currentTimeMillis() + TimeUnit.DAYS.toMillis(3)
            }
            DurationChip(
                label = "7 days",
                isSelected = selectedUntil > System.currentTimeMillis() && selectedUntil - System.currentTimeMillis() in (TimeUnit.DAYS.toMillis(
                    6
                ) + 1)..TimeUnit.DAYS.toMillis(7)
            ) {
                selectedUntil = System.currentTimeMillis() + TimeUnit.DAYS.toMillis(7)
            }
            DurationChip(
                label = "21 days",
                isSelected = selectedUntil > System.currentTimeMillis() && selectedUntil - System.currentTimeMillis() in (TimeUnit.DAYS.toMillis(
                    20
                ) + 1)..TimeUnit.DAYS.toMillis(21)
            ) {
                selectedUntil = System.currentTimeMillis() + TimeUnit.DAYS.toMillis(21)
            }
            DurationChip(
                label = "30 days",
                isSelected = selectedUntil > System.currentTimeMillis() && selectedUntil - System.currentTimeMillis() in (TimeUnit.DAYS.toMillis(
                    29
                ) + 1)..TimeUnit.DAYS.toMillis(30)
            ) {
                selectedUntil = System.currentTimeMillis() + TimeUnit.DAYS.toMillis(30)
            }
        }

        Spacer(modifier = Modifier.height(16.dp))
        Text("Custom", style = MaterialTheme.typography.headlineMedium)
        Spacer(modifier = Modifier.height(8.dp))

        CustomDurationPicker(onPickMillis = { millis ->
            // set selectedUntil to now + millis
            if (millis > 0) selectedUntil = System.currentTimeMillis() + millis
        })

        Spacer(modifier = Modifier.height(16.dp))

        // Selected summary + clear control
        if (selectedUntil > System.currentTimeMillis()) {
            val remainingLabel = formatRemainingDetailed(selectedUntil - System.currentTimeMillis())
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    "Selected: $remainingLabel",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.tertiary
                )
                TextButton(onClick = {
                    selectedUntil = 0L
                    onClearSelection()
                }) {
                    Text("Clear")
                }
            }
        } else {
            Text("No duration selected", style = MaterialTheme.typography.bodyMedium)
        }
    }
}


@Composable
fun DurationChip(label: String, isSelected: Boolean = false, onClick: () -> Unit) {
    AssistChip(
        onClick = onClick,
        label = { Text(label) },
        colors = AssistChipDefaults.assistChipColors(
            containerColor = if (isSelected) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.surface,
            labelColor = if (isSelected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface
        ),
        modifier = Modifier.padding(vertical = 4.dp)
    )
}


@Composable
fun CustomDurationPicker(onPickMillis: (Long) -> Unit) {
    var daysText by remember { mutableStateOf("") }
    var hoursText by remember { mutableStateOf("") }
    var minutesText by remember { mutableStateOf("") }

    Column(modifier = Modifier.fillMaxWidth(), horizontalAlignment = Alignment.End) {

        Row(
            modifier = Modifier
                .fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            OutlinedTextField(
                placeholder = {
                    Text("0")
                },
                value = daysText,
                onValueChange = { daysText = it.filter { c -> c.isDigit() } },
                label = { Text("D") },
                modifier = Modifier.width(70.dp)
            )
            OutlinedTextField(
                value = hoursText,
                onValueChange = { hoursText = it.filter { c -> c.isDigit() } },
                label = { Text("H") },
                modifier = Modifier.width(80.dp)
            )
            OutlinedTextField(
                value = minutesText,
                onValueChange = { minutesText = it.filter { c -> c.isDigit() } },
                label = { Text("M") },
                modifier = Modifier.width(80.dp)
            )
            Spacer(modifier = Modifier.width(8.dp))
        }

        Button(onClick = {
            val d = (daysText.toLongOrNull() ?: 0L)
            val h = (hoursText.toLongOrNull() ?: 0L)
            val m = (minutesText.toLongOrNull() ?: 0L)
            val totalMillis =
                TimeUnit.DAYS.toMillis(d) + TimeUnit.HOURS.toMillis(h) + TimeUnit.MINUTES.toMillis(m)
            if (totalMillis > 0L) onPickMillis(totalMillis)
        }) {
            Text("Set")
        }
    }
}
