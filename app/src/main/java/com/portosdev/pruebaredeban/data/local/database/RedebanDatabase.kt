package com.portosdev.pruebaredeban.data.local.database

import androidx.room.Database
import androidx.room.RoomDatabase
import com.portosdev.pruebaredeban.data.local.dao.TransactionDao
import com.portosdev.pruebaredeban.data.local.entity.TransactionEntity

@Database(
    entities = [TransactionEntity::class],
    version = 2,
    exportSchema = false
)
abstract class RedebanDatabase : RoomDatabase() {
    abstract fun transactionDao(): TransactionDao
}
