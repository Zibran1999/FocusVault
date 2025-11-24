package com.zibran.focusvault.navigation

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.zibran.focusvault.ui.presentation.home.AppsViewModel
import com.zibran.focusvault.ui.presentation.home.HomeScreen

@Composable
fun HomeNavHost(viewModel: AppsViewModel) {
    Box(modifier = Modifier.fillMaxSize()) {
        HomeScreen(viewModel = viewModel )
    }
}
