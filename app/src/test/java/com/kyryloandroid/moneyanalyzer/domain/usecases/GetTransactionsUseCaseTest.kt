package com.kyryloandroid.moneyanalyzer.domain.usecases

import app.cash.turbine.test
import com.kyryloandroid.moneyanalyzer.domain.model.TransactionType
import com.kyryloandroid.moneyanalyzer.domain.model.category.Category
import com.kyryloandroid.moneyanalyzer.domain.model.transaction.Transaction
import com.kyryloandroid.moneyanalyzer.domain.model.transaction.TransactionWithCategory
import com.kyryloandroid.moneyanalyzer.domain.repository.TransactionRepository
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Test

class GetTransactionsUseCaseTest {

    @Test
    fun `invoke returns flow of transactions with category from repository`() = runTest {
        val transactions = listOf(
            TransactionWithCategory(
                transaction = Transaction(1L, 10L, 1000L, "Paycheck", 200L),
                category = Category(10L, "Salary", null, true, TransactionType.INCOME)
            )
        )
        val repository: TransactionRepository = mockk()
        every { repository.getTransactions() } returns flowOf(transactions)
        val useCase = GetTransactionsUseCase(repository)

        useCase().test {
            assertEquals(transactions, awaitItem())
            awaitComplete()
        }
    }
}
