package com.zibran.focusvault.data.repository

import com.zibran.focusvault.data.model.AppUiModel

class InMemoryRepo(private val initial: List<AppUiModel>) : AppsRepository {
    private val map = initial.associateBy { it.packageName }.toMutableMap()
    override suspend fun loadInstalledApps(): List<AppUiModel> = map.values.toList()
    override suspend fun saveBlock(packageName: String, untilMillis: Long) {
        map[packageName] = map[packageName]?.copy(blockedUntil = untilMillis) ?: AppUiModel(packageName, packageName, null, untilMillis)
    }
    override suspend fun clearBlock(packageName: String) {
        map[packageName] = map[packageName]?.copy(blockedUntil = 0L) ?: AppUiModel(packageName, packageName, null, 0L)
    }
    override suspend fun getBlockedUntil(packageName: String): Long = map[packageName]?.blockedUntil ?: 0L
}