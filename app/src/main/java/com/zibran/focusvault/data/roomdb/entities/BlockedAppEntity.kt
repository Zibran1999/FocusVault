package com.zibran.focusvault.data.roomdb.entities

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "blocked_apps")
data class BlockedAppEntity(
    @PrimaryKey val packageName: String,
    val blockedUntil: Long,
    val createdAt: Long = System.currentTimeMillis()
)
