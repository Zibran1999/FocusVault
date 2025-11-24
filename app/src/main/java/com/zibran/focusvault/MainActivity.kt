package com.zibran.focusvault

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.lifecycle.viewmodel.compose.viewModel
import com.zibran.focusvault.navigation.HomeNavHost
import com.zibran.focusvault.ui.presentation.home.AppsViewModel
import com.zibran.focusvault.ui.theme.FocusVaultTheme


class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val vm: AppsViewModel = viewModel(
                factory = AppsViewModel.Factory.createWithContext(applicationContext)
            )
            FocusVaultTheme {
                HomeNavHost(vm)
            }
        }
    }
}

@Composable
fun Greeting(name: String, modifier: Modifier = Modifier) {
    Text(
        text = "Hello $name!",
        modifier = modifier
    )
}

@Preview(showBackground = true)
@Composable
fun GreetingPreview() {
    FocusVaultTheme {
        Greeting("Android")
    }
}