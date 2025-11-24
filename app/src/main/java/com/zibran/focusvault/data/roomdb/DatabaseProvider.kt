package com.zibran.focusvault.data.roomdb

import android.content.Context
import androidx.room.Room

object DatabaseProvider {
    @Volatile
    private var INSTANCE: AppDatabase? = null

    fun getDatabase(context: Context): AppDatabase {
        return INSTANCE ?: synchronized(this) {
            val inst = Room.databaseBuilder(context.applicationContext, AppDatabase::class.java, "focusvault.db")
                //.openHelperFactory(supportFactory) // <-- where encrypted SupportFactory would be plugged
                //.addMigrations(MIGRATION_1_2) // add migrations as you evolve schema
                .build()
            INSTANCE = inst
            inst
        }
    }
}
