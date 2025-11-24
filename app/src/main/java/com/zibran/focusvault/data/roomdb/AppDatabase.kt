package com.zibran.focusvault.data.roomdb

import androidx.room.Database
import androidx.room.RoomDatabase
import com.zibran.focusvault.data.roomdb.dao.AppDao
import com.zibran.focusvault.data.roomdb.entities.AppInfoEntity
import com.zibran.focusvault.data.roomdb.entities.BlockedAppEntity
import com.zibran.focusvault.data.roomdb.entities.CategoryOverrideEntity
import com.zibran.focusvault.data.roomdb.entities.DraftSelectionEntity

@Database(
    entities = [AppInfoEntity::class, BlockedAppEntity::class, DraftSelectionEntity::class, CategoryOverrideEntity::class],
    version = 1,
    exportSchema = true
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun appDao(): AppDao
}
