package com.messenger.kotlincoroutinespractice.domain.usecases

import com.messenger.kotlincoroutinespractice.domain.model.TransactionType
import com.messenger.kotlincoroutinespractice.domain.repository.TransactionRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject

class GetTotalSumUseCase @Inject constructor(
    private val transactionRepository: TransactionRepository
) {
    operator fun invoke(): Flow<Long> {
        return transactionRepository.getTransactions().map { items ->
            items.sumOf {
                when (it.category.type) {
                    TransactionType.INCOME -> it.transaction.amount
                    TransactionType.EXPENSE -> -it.transaction.amount
                }
            }
        }
    }
}