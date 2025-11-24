package com.zibran.focusvault.data.roomdb

import android.content.Context

object AppDatabaseHolder {
    @Volatile private var INSTANCE: AppDatabase? = null
    fun db(context: Context): AppDatabase {
        return INSTANCE ?: synchronized(this) {
            val inst = DatabaseProvider.getDatabase(context)
            INSTANCE = inst
            inst
        }
    }
}
