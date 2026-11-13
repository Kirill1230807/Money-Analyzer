package com.messenger.kotlincoroutinespractice.domain.repository

import com.messenger.kotlincoroutinespractice.domain.model.transaction.Transaction
import com.messenger.kotlincoroutinespractice.domain.model.transaction.TransactionWithCategory
import kotlinx.coroutines.flow.Flow

interface TransactionRepository {
    fun getTransactions(): Flow<List<TransactionWithCategory>>
    suspend fun insertTransaction(
        transaction: Transaction
        )

    fun getThreeLatestTransactions(): Flow<List<TransactionWithCategory>>
}