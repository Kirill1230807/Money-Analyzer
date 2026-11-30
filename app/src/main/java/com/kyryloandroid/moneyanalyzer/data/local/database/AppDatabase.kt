package com.kyryloandroid.moneyanalyzer.data.local.database

import androidx.room.Database
import androidx.room.RoomDatabase
import com.kyryloandroid.moneyanalyzer.data.local.dao.CategoryDao
import com.kyryloandroid.moneyanalyzer.data.local.dao.TransactionDao
import com.kyryloandroid.moneyanalyzer.data.local.entity.category.CategoryEntity
import com.kyryloandroid.moneyanalyzer.data.local.entity.transaction.TransactionEntity

@Database(
    entities = [
        CategoryEntity::class,
        TransactionEntity::class
    ],
    version = 3,
    exportSchema = true
)
abstract class AppDatabase: RoomDatabase() {
    abstract fun categoryDao(): CategoryDao
    abstract fun transactionDao(): TransactionDao
}