package com.kyryloandroid.moneyanalyzer.domain.usecases

import com.kyryloandroid.moneyanalyzer.domain.model.TransactionType
import com.kyryloandroid.moneyanalyzer.domain.repository.TransactionRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject

class GetTotalExpenseUseCase @Inject constructor(
    private val transactionRepository: TransactionRepository
) {
    operator fun invoke(): Flow<Long> {
        return transactionRepository.getTransactions().map { items ->
            items.filter { it.category.type == TransactionType.EXPENSE }
                .sumOf { it.transaction.amount }
        }
    }
}