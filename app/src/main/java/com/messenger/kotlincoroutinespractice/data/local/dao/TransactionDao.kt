package com.messenger.kotlincoroutinespractice.data.local.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Transaction
import com.messenger.kotlincoroutinespractice.data.local.entity.relation.TransactionWithCategoryEntity
import com.messenger.kotlincoroutinespractice.data.local.entity.transaction.TransactionEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface TransactionDao {
    @Insert
    suspend fun insertTransaction(transactionEntity: TransactionEntity)

    @Delete
    suspend fun deleteTransaction(transaction: TransactionEntity)

    @Transaction
    @Query("SELECT * FROM transactions ORDER BY date DESC")
    fun getAllTransactionsWithCategory(): Flow<List<TransactionWithCategoryEntity>>

    @Transaction
    @Query("SELECT * FROM transactions WHERE id = :id")
    suspend fun getTransaction(id: Long): TransactionWithCategoryEntity?

    @Transaction
    @Query("SELECT * FROM transactions ORDER By date DESC LIMIT 3")
    fun getLatestTransaction(): Flow<List<TransactionWithCategoryEntity>>
}