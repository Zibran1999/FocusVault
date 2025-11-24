package com.zibran.focusvault.ui.presentation.components

import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import com.zibran.focusvault.data.model.AppUiModel
import com.zibran.focusvault.ui.presentation.details.AppDetailScreen

@Composable
fun AppDetailDialog(
    app: AppUiModel,
    onDismiss: () -> Unit,
    onBlockNow: (Long) -> Unit // called only when Done is pressed with a valid selection
) {
    // selection state lifted to dialog so Done button can read it
    var selectedUntil by remember { mutableLongStateOf(0L) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(app.label) },
        text = {
            AppDetailScreen(
                app = app,
                preselectedUntil = selectedUntil,
                onSelectDuration = { sel -> selectedUntil = sel },
                onClearSelection = { selectedUntil = 0L }
            )
        },
        confirmButton = {
            // Done button enabled only when selectedUntil is set and in the future
            val enabled = selectedUntil > System.currentTimeMillis()
            Button(
                onClick = {
                    if (enabled) {
                        onBlockNow(selectedUntil)
                    }
                },
                enabled = enabled
            ) {
                Text("Done")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}
