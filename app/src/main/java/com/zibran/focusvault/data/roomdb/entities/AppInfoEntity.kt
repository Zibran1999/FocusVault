package com.zibran.focusvault.data.roomdb.entities

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "apps")
data class AppInfoEntity(
    @PrimaryKey val packageName: String,
    val label: String,
    val category: String = "OTHER",
    val lastSeenAt: Long = System.currentTimeMillis()
)
