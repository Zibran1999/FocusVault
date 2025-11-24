package com.zibran.focusvault.data.repository

import com.zibran.focusvault.data.model.AppUiModel

interface AppsRepository {
    suspend fun loadInstalledApps(): List<AppUiModel>
    suspend fun saveBlock(packageName: String, untilMillis: Long)
    suspend fun clearBlock(packageName: String)
    suspend fun getBlockedUntil(packageName: String): Long
}