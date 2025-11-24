package com.zibran.focusvault.ui.presentation.components

import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import com.zibran.focusvault.data.model.AppUiModel
import com.zibran.focusvault.ui.presentation.details.AppDetailScreen
import com.zibran.focusvault.ui.presentation.home.AppsViewModel

@Composable
fun AppDetailDialog(
    app: AppUiModel,
    viewModel: AppsViewModel,
    onDismiss: () -> Unit,
    onBlockNow: (Long) -> Unit // called when Done pressed
) {
    var selectedUntil by remember { mutableLongStateOf(0L) }

    // Preload draft from DB when dialog opens
    LaunchedEffect(app.packageName) {
        viewModel.loadDraftAsync(app.packageName, onLoaded = { draft ->
            selectedUntil = draft

        })
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(app.label) },
        text = {
            AppDetailScreen(
                app = app,
                preselectedUntil = selectedUntil,
                onSelectDuration = { sel ->
                    selectedUntil = sel
                    // persist draft as user selects
                    if (sel > 0L) viewModel.saveDraftAsync(app.packageName, sel)
                    else viewModel.saveDraftAsync(app.packageName, 0L)
                },
                onClearSelection = {
                    selectedUntil = 0L
                    viewModel.saveDraftAsync(app.packageName, 0L)
                }
            )
        },
        confirmButton = {
            val enabled = selectedUntil > System.currentTimeMillis()
            Button(onClick = {
                if (enabled) {
                    // Apply the block (this will persist via ViewModel/repo)
                    onBlockNow(selectedUntil)
                    // clear draft
                    viewModel.saveDraftAsync(app.packageName, 0L)
                }
            }, enabled = enabled) {
                Text("Done")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}
