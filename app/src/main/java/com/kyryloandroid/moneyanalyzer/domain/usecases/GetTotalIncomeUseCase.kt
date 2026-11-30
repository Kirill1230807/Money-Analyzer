package com.kyryloandroid.moneyanalyzer.domain.usecases

import com.kyryloandroid.moneyanalyzer.domain.model.TransactionType
import com.kyryloandroid.moneyanalyzer.domain.repository.TransactionRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject

class GetTotalIncomeUseCase @Inject constructor(
    private val transactionRepository: TransactionRepository
) {
    operator fun invoke(): Flow<Long> {
        return transactionRepository.getTransactions().map { items ->
            items.filter { it.category.type == TransactionType.INCOME }
                .sumOf { it.transaction.amount }
        }
    }
}