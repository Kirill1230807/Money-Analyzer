package com.messenger.kotlincoroutinespractice.data.repositoryImpl

import com.messenger.kotlincoroutinespractice.data.local.dao.TransactionDao
import com.messenger.kotlincoroutinespractice.data.local.entity.relation.toDomain
import com.messenger.kotlincoroutinespractice.data.local.entity.transaction.toEntity
import com.messenger.kotlincoroutinespractice.domain.model.transaction.Transaction
import com.messenger.kotlincoroutinespractice.domain.model.transaction.TransactionWithCategory
import com.messenger.kotlincoroutinespractice.domain.repository.TransactionRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject

class TransactionRepositoryImpl @Inject constructor(
    private val transactionDao: TransactionDao
) : TransactionRepository {
    override fun getTransactions(): Flow<List<TransactionWithCategory>> {
        return transactionDao.getAllTransactionsWithCategory().map { transactionEntities ->
            transactionEntities.map {
                it.toDomain()
            }
        }
    }

    override suspend fun insertTransaction(
        transaction: Transaction
    ) {
        val transaction = transaction.toEntity()
        transactionDao.insertTransaction(transaction)
    }

    override fun getThreeLatestTransactions(): Flow<List<TransactionWithCategory>> {
        return transactionDao.getLatestTransaction().map { transactionEntities ->
            transactionEntities.map { it.toDomain() }
        }
    }
}