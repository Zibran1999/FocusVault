package com.zibran.focusvault.ui.presentation.home

import android.content.Context
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.zibran.focusvault.data.model.AppUiModel
import com.zibran.focusvault.data.repository.AppsRepository
import com.zibran.focusvault.data.repository.installapp.InstalledAppsRepository
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

class AppsViewModel(private val repo: AppsRepository) : ViewModel() {
    val apps = mutableStateListOf<AppUiModel>()
    val selectedApp = mutableStateOf<AppUiModel?>(null)
    val isLoading = mutableStateOf(true)
    init {
        viewModelScope.launch {
            isLoading.value = true
            val list = repo.loadInstalledApps()
            apps.clear()
            apps.addAll(list)
            isLoading.value = false
            // optionally start a ticker to update countdown UI
            launch {
                while (true) {
                    // Refresh each second for countdown UI (lightweight)
                    apps.forEachIndexed { idx, item ->
                        // no-op here because blockedUntil is updated via repo operations
                        // but trigger recomposition by reassigning same object if needed
                    }
                    delay(1000)
                }
            }
        }
    }

    fun select(app: AppUiModel) {
        selectedApp.value = app
    }

    fun toggleBlock(app: AppUiModel, untilMillis: Long, onBlocked: (AppUiModel) -> Unit, onError: (String) -> Unit) {
        viewModelScope.launch {
            try {
                if (untilMillis > System.currentTimeMillis()) {
                    // persist rule
                    repo.saveBlock(app.packageName, untilMillis)
                    // TODO: call DevicePolicyHelper.suspendPackages(...) here (DO only)
                    // DevicePolicyHelper.suspendPackages(context, arrayOf(app.packageName), true)
                    // schedule WorkManager to unsuspend at untilMillis
                    // WorkManagerHelper.scheduleUnblock(app.packageName, untilMillis)
                    // update UI model
                    val new = app.copy(blockedUntil = untilMillis)
                    updateAppInList(new)
                    onBlocked(new)
                } else {
                    // immediate unblock
                    repo.clearBlock(app.packageName)
                    // TODO: unsuspend package via DPM
                    val new = app.copy(blockedUntil = 0L)
                    updateAppInList(new)
                }
            } catch (e: Exception) {
                onError(e.localizedMessage ?: "Error")
            }
        }
    }


    private fun updateAppInList(newModel: AppUiModel) {
        val i = apps.indexOfFirst { it.packageName == newModel.packageName }
        if (i >= 0) apps[i] = newModel
    }

    object Factory {

        fun createWithContext(context: Context): ViewModelProvider.Factory {
            val repo = InstalledAppsRepository(context)
            return object : ViewModelProvider.Factory {
                override fun <T : ViewModel> create(modelClass: Class<T>): T {
                    @Suppress("UNCHECKED_CAST")
                    return AppsViewModel(repo) as T
                }
            }
        }
    }

}
