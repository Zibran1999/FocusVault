package com.zibran.focusvault.ui.presentation.home

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DividerDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import com.zibran.focusvault.ui.presentation.components.AppDetailDialog
import com.zibran.focusvault.ui.presentation.components.AppRow
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(viewModel: AppsViewModel) {
    val apps = viewModel.apps
    val selected = viewModel.selectedApp
    val isLoading by remember { viewModel.isLoading }
    val snackbarHostState = remember { SnackbarHostState() }
    val coroutineScope = rememberCoroutineScope()
    var tickerNow by remember { mutableLongStateOf(System.currentTimeMillis()) }
    LaunchedEffect(Unit) {
        while (true) {
            tickerNow = System.currentTimeMillis()
            kotlinx.coroutines.delay(1000L) // 1s updates; change to 60_000L for per-minute
        }
    }
    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            TopAppBar(
                title = { Text("FocusVault", color = MaterialTheme.colorScheme.onPrimary) },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.primary)
            )
        }
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(it)
        ) {

            if (isLoading) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator()
                }
            } else {
                LazyColumn(modifier = Modifier.fillMaxSize()) {
                    items(apps, key = { it.packageName }) { app ->
                        AppRow(
                            app = app,
                            tickerNow = tickerNow,
                            onSelect = { viewModel.select(app) },
                            onToggle = { pkg, until ->
                                viewModel.toggleBlock(
                                    app, until,
                                    onBlocked = {
                                        coroutineScope.launch {
                                            snackbarHostState.showSnackbar("${app.label} has been blocked!")
                                        }
                                    },
                                    onError = { error ->
                                        coroutineScope.launch {
                                            snackbarHostState.showSnackbar("Failed to block ${app.label}: $error")
                                        }
                                    }
                                )
                            },
                            onRequestCustom = { viewModel.select(app) }
                        )
                        HorizontalDivider(
                            Modifier,
                            DividerDefaults.Thickness,
                            DividerDefaults.color
                        )
                    }
                }
            }



            selected.value?.let { s ->
                AppDetailDialog(
                    app = s,
                    viewModel = viewModel,
                    onDismiss = { viewModel.selectedApp.value = null },
                    onBlockNow = { until ->
                        viewModel.toggleBlock(s, until, {}, {})
                        viewModel.selectedApp.value = null
                    }
                )
            }


        }
    }


}
