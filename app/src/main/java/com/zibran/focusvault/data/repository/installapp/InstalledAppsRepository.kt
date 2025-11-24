package com.zibran.focusvault.data.repository.installapp

import android.annotation.SuppressLint
import android.content.Context
import com.zibran.focusvault.data.enums.AppCategory
import com.zibran.focusvault.data.model.AppUiModel
import com.zibran.focusvault.data.repository.AppsRepository
import com.zibran.focusvault.utils.packageclassifier.AppCategoryClassifier
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext


class InstalledAppsRepository(private val context: Context) : AppsRepository {

    @SuppressLint("QueryPermissionsNeeded")
    override suspend fun loadInstalledApps(): List<AppUiModel> = withContext(Dispatchers.IO) {
        val pm = context.packageManager
        val apps = pm.getInstalledApplications(0)
            .filter { pm.getLaunchIntentForPackage(it.packageName) != null } // user-launchable
            .map { ai ->
                val label = pm.getApplicationLabel(ai).toString()
                val icon = try { pm.getApplicationIcon(ai.packageName) } catch (_: Exception) { null }
                val pkg = ai.packageName
                val category = AppCategoryClassifier.classify(context, pkg)
                Triple(label, pkg, Pair(icon, category))
            }.map { (label, pkg, iconCat) ->
                val icon = iconCat.first
                val category = iconCat.second
              AppUiModel(label = label, packageName = pkg, icon = icon, blockedUntil = 0L).also {
                    // optional: attach category via extension or map if AppUiModel needs it
                }
            }

        // We need to sort by category priority then alphabetically
        val sorted = apps.sortedWith(compareBy({ priorityFor(it.packageName) }, { it.label.lowercase() }))
        sorted
    }

    // helper priority mapping using classifier
    private fun priorityFor(pkg: String): Int {
        return when (AppCategoryClassifier.classify(context, pkg)) {
        AppCategory.SOCIAL -> 0
           AppCategory.ECOMMERCE -> 1
           AppCategory.OTHER -> 2
        }
    }

    override suspend fun saveBlock(packageName: String, untilMillis: Long) {
        // TODO: persist (Room or SharedPreferences)
    }

    override suspend fun clearBlock(packageName: String) {
        // TODO
    }

    override suspend fun getBlockedUntil(packageName: String): Long {
        // TODO
        return 0L
    }
}
