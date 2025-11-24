package com.zibran.focusvault.data.roomdb.dao

import androidx.room.*
import com.zibran.focusvault.data.roomdb.entities.AppInfoEntity
import com.zibran.focusvault.data.roomdb.entities.BlockedAppEntity
import com.zibran.focusvault.data.roomdb.entities.CategoryOverrideEntity
import com.zibran.focusvault.data.roomdb.entities.DraftSelectionEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface AppDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertApp(app: AppInfoEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertApps(apps: List<AppInfoEntity>)

    @Query("SELECT * FROM apps ORDER BY label COLLATE NOCASE ASC")
    fun getAllAppsFlow(): Flow<List<AppInfoEntity>>

    @Query("SELECT * FROM apps WHERE packageName = :pkg LIMIT 1")
    suspend fun getApp(pkg: String): AppInfoEntity?

    // Block rules
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertBlocked(block: BlockedAppEntity)

    @Query("SELECT * FROM blocked_apps")
    fun getAllBlockedFlow(): Flow<List<BlockedAppEntity>>

    @Query("SELECT * FROM blocked_apps")
    suspend fun getAllBlockedOnce(): List<BlockedAppEntity>
    @Query("SELECT blockedUntil FROM blocked_apps WHERE packageName = :pkg LIMIT 1")
    suspend fun getBlockedUntil(pkg: String): Long?

    @Query("DELETE FROM blocked_apps WHERE packageName = :pkg")
    suspend fun deleteBlocked(pkg: String)

    // Drafts
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertDraft(draft: DraftSelectionEntity)

    @Query("SELECT selectedUntil FROM draft_selection WHERE packageName = :pkg LIMIT 1")
    suspend fun getDraft(pkg: String): Long?

    @Query("DELETE FROM draft_selection WHERE packageName = :pkg")
    suspend fun deleteDraft(pkg: String)

    // Overrides
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertOverride(overrideEntity: CategoryOverrideEntity)

    @Query("SELECT category FROM category_overrides WHERE packageName = :pkg LIMIT 1")
    suspend fun getOverrideCategory(pkg: String): String?


}
