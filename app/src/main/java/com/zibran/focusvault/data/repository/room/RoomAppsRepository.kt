package com.zibran.focusvault.data.repository.room

import android.content.Context
import android.content.pm.PackageManager
import com.zibran.focusvault.data.enums.AppCategory
import com.zibran.focusvault.data.model.AppUiModel
import com.zibran.focusvault.data.repository.AppsRepository
import com.zibran.focusvault.data.roomdb.AppDatabaseHolder
import com.zibran.focusvault.data.roomdb.entities.AppInfoEntity
import com.zibran.focusvault.data.roomdb.entities.BlockedAppEntity
import com.zibran.focusvault.data.roomdb.entities.CategoryOverrideEntity
import com.zibran.focusvault.data.roomdb.entities.DraftSelectionEntity
import com.zibran.focusvault.utils.packageclassifier.AppCategoryClassifier
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.withContext

class RoomAppsRepository(private val context: Context) : AppsRepository {

    private val dao = AppDatabaseHolder.db(context).appDao()
    private val pm: PackageManager = context.packageManager

    // Observe merged apps with blocked info
    fun observeAppsUiModels(): Flow<List<AppUiModel>> {
        val appsFlow = dao.getAllAppsFlow()
        val blockedFlow = dao.getAllBlockedFlow()
        return appsFlow.combine(blockedFlow) { apps, blocked ->
            val blockedMap = blocked.associateBy { it.packageName }
            apps.map { ai ->
                val blockedUntil = blockedMap[ai.packageName]?.blockedUntil ?: 0L
                AppUiModel(
                    label = ai.label,
                    packageName = ai.packageName,
                    icon = loadIconOrNull(ai.packageName),
                    blockedUntil = blockedUntil,
                    category = when (ai.category.uppercase()) {
                        "SOCIAL" -> AppCategory.SOCIAL
                        "ECOMMERCE" -> AppCategory.ECOMMERCE
                        else -> AppCategory.OTHER
                    }
                )
            }
        }.map { list ->
            // sorting: social (0), ecommerce (1), others (2) then alphabetical
            list.sortedWith(compareBy({ priorityFor(it) }, { it.label.lowercase() }))
        }.flowOn(Dispatchers.IO)
    }

    // seed DB from PackageManager and return UI models once
    override suspend fun loadInstalledApps(): List<AppUiModel> = withContext(Dispatchers.IO) {
        val installed = pm.getInstalledApplications(0)
            .filter { pm.getLaunchIntentForPackage(it.packageName) != null }
            .map { ai ->
                val label = pm.getApplicationLabel(ai).toString()
                val category = AppCategoryClassifier.classify(context, ai.packageName).name
                AppInfoEntity(
                    packageName = ai.packageName,
                    label = label,
                    category = category,
                    lastSeenAt = System.currentTimeMillis()
                )
            }

        dao.upsertApps(installed)

        // build UI models
        return@withContext installed.map {
            val blocked = dao.getBlockedUntil(it.packageName) ?: 0L
            AppUiModel(
                label = it.label,
                packageName = it.packageName,
                icon = loadIconOrNull(it.packageName),
                blockedUntil = blocked,
                category = AppCategoryClassifier.classify(context, it.packageName)
            )
        }.sortedWith(compareBy({ priorityForByCategory(it.category) }, { it.label.lowercase() }))
    }

    override suspend fun saveBlock(packageName: String, untilMillis: Long) =
        withContext(Dispatchers.IO) {
            dao.upsertBlocked(
                BlockedAppEntity(
                    packageName = packageName,
                    blockedUntil = untilMillis
                )
            )
        }

    override suspend fun clearBlock(packageName: String) = withContext(Dispatchers.IO) {
        dao.deleteBlocked(packageName)
    }

    override suspend fun getBlockedUntil(packageName: String): Long = withContext(Dispatchers.IO) {
        dao.getBlockedUntil(packageName) ?: 0L
    }

    suspend fun getAllBlockedOnce(): List<BlockedAppEntity> =
        withContext(Dispatchers.IO) {
            dao.getAllBlockedOnce()
        }

    // Drafts
    suspend fun saveDraftSelection(pkg: String, untilMillis: Long) = withContext(Dispatchers.IO) {
        dao.upsertDraft(DraftSelectionEntity(packageName = pkg, selectedUntil = untilMillis))
    }

    suspend fun getDraftSelection(pkg: String): Long = withContext(Dispatchers.IO) {
        dao.getDraft(pkg) ?: 0L
    }

    suspend fun clearDraft(pkg: String) = withContext(Dispatchers.IO) {
        dao.deleteDraft(pkg)
    }

    // Overrides
    suspend fun setCategoryOverride(pkg: String, category: String) = withContext(Dispatchers.IO) {
        dao.upsertOverride(CategoryOverrideEntity(packageName = pkg, category = category))
    }

    // Helpers
    private fun loadIconOrNull(pkg: String) = try {
        pm.getApplicationIcon(pkg)
    } catch (_: Exception) {
        null
    }

    private fun priorityFor(item: AppUiModel): Int = priorityForByCategory(item.category)

    private fun priorityForByCategory(c: AppCategory): Int {
        return when (c) {
            AppCategory.SOCIAL -> 0
            AppCategory.ECOMMERCE -> 1
            else -> 2
        }
    }
}
