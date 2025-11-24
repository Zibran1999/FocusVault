package com.zibran.focusvault.ui.presentation.home

import android.app.Application
import android.content.Context
import android.util.Log
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.application
import androidx.lifecycle.viewModelScope
import com.zibran.focusvault.data.dpcblocker.dpc.DevicePolicyHelper
import com.zibran.focusvault.data.model.AppUiModel
import com.zibran.focusvault.data.repository.AppsRepository
import com.zibran.focusvault.data.repository.installapp.InstalledAppsRepository
import com.zibran.focusvault.data.repository.room.RoomAppsRepository
import com.zibran.focusvault.data.worker.WorkHelper
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class AppsViewModel(
    private val repo: RoomAppsRepository, private val context: Application
) : AndroidViewModel(context) {
    val apps = mutableStateListOf<AppUiModel>()
    val isLoading = mutableStateOf(true)
    val selectedApp = mutableStateOf<AppUiModel?>(null)

    init {
        viewModelScope.launch {
            isLoading.value = true
            // seed DB
            repo.loadInstalledApps()
            // observe flow
            repo.observeAppsUiModels().collect { list ->
                apps.clear()
                apps.addAll(list)
                isLoading.value = false
            }
        }
    }

    fun select(app: AppUiModel) {
        selectedApp.value = app
    }

    // inside AppsViewModel
    fun toggleBlock(
        app: AppUiModel,
        untilMillis: Long,
        onBlocked: (AppUiModel) -> Unit,
        onError: (String) -> Unit
    ) {
        viewModelScope.launch {
            try {
                val now = System.currentTimeMillis()
                if (untilMillis > now) {
                    // 1) persist rule to DB
                    repo.saveBlock(app.packageName, untilMillis)

                    // 2) call DevicePolicyManager to suspend the package (if DO)
                    try {
                        if (DevicePolicyHelper.isDeviceOwner(application)) {
                            DevicePolicyHelper.setPackagesSuspended(
                                application,
                                arrayOf(app.packageName),
                                true
                            )
                        } else {
                            Log.e(
                                "c",
                                "App not device owner — cannot enforce system-level block."
                            )
                            // Optionally show user message: "App not device owner — cannot enforce system-level block."
                        }
                    } catch (e: Exception) {
                        // DPM failed; still proceed to schedule unsuspend so DB state consistent
                        onError("DPM error: ${e.localizedMessage}")
                    }

                    // 3) schedule WorkManager to unsuspend at untilMillis
                    WorkHelper.scheduleUnblock(application, app.packageName, untilMillis)

                    // 4) update UI model in memory
                    val newModel = app.copy(blockedUntil = untilMillis)
                    updateAppInList(newModel)
                    onBlocked(newModel)
                } else {
                    // unblock immediately
                    // cancel any scheduled worker
                    WorkHelper.cancelUnblock(application, app.packageName)

                    // unsuspend via DPM
                    try {
                        if (DevicePolicyHelper.isDeviceOwner(application)) {
                            DevicePolicyHelper.setPackagesSuspended(
                                application,
                                arrayOf(app.packageName),
                                false
                            )
                        }
                    } catch (e: Exception) {
                        onError("DPM error: ${e.localizedMessage}")
                    }

                    // clear DB rule
                    repo.clearBlock(app.packageName)
                    val newModel = app.copy(blockedUntil = 0L)
                    updateAppInList(newModel)
                    onBlocked(newModel)
                }
            } catch (e: Exception) {
                onError(e.message ?: "Unknown error")
            }
        }
    }

    private fun updateAppInList(newModel: AppUiModel) {
        val i = apps.indexOfFirst { it.packageName == newModel.packageName }
        if (i >= 0) apps[i] = newModel
    }

    fun saveDraftAsync(pkg: String, untilMillis: Long) {
        viewModelScope.launch {
            try {
                repo.saveDraftSelection(pkg, untilMillis) // RoomAppsRepository method
            } catch (e: Exception) {
                // log or surface error
            }
        }
    }

    fun clearDraftAsync(pkg: String) {
        viewModelScope.launch {
            try {
                repo.clearDraft(pkg)
            } catch (_: Exception) {
            }
        }
    }

    // loadDraft returns Long but is a suspend; helper to expose via callback
    fun loadDraftAsync(pkg: String, onLoaded: (Long) -> Unit) {
        viewModelScope.launch {
            val value = try {
                repo.getDraftSelection(pkg)
            } catch (_: Exception) {
                0L
            }
            onLoaded(value)
        }
    }

    object Factory {
        fun createWithContext(ctx: Context): ViewModelProvider.Factory {
            return object : ViewModelProvider.Factory {
                override fun <T : ViewModel> create(modelClass: Class<T>): T {
                    val repo = RoomAppsRepository(ctx.applicationContext)
                    @Suppress("UNCHECKED_CAST")
                    return AppsViewModel(repo, ctx.applicationContext as Application) as T
                }
            }
        }
    }

}
