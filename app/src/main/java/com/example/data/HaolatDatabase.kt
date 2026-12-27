package com.example.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [PersonEntity::class, TransactionEntity::class],
    version = 1,
    exportSchema = false
)
abstract class HaolatDatabase : RoomDatabase() {
    abstract fun ledgerDao(): LedgerDao

    companion object {
        @Volatile
        private var INSTANCE: HaolatDatabase? = null

        fun getInstance(context: Context): HaolatDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    HaolatDatabase::class.java,
                    "haolat_hisab.db"
                ).build().also { INSTANCE = it }
            }
        }
    }
}
