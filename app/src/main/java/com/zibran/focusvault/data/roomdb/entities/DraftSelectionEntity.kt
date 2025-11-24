package com.zibran.focusvault.data.roomdb.entities

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "draft_selection")
data class DraftSelectionEntity(
    @PrimaryKey val packageName: String,
    val selectedUntil: Long
)
