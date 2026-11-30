package com.kyryloandroid.moneyanalyzer.domain.repository

import com.kyryloandroid.moneyanalyzer.domain.model.transaction.Transaction
import com.kyryloandroid.moneyanalyzer.domain.model.transaction.TransactionWithCategory
import kotlinx.coroutines.flow.Flow

interface TransactionRepository {
    fun getTransactions(): Flow<List<TransactionWithCategory>>
    suspend fun insertTransaction(
        transaction: Transaction
        )

    fun getThreeLatestTransactions(): Flow<List<TransactionWithCategory>>
}