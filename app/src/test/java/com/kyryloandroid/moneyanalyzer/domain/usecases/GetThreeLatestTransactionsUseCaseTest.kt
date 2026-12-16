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

class GetThreeLatestTransactionsUseCaseTest {

    @Test
    fun `invoke returns flow of three latest transactions from repository`() = runTest {
        val category = Category(1L, "Food", null, true, TransactionType.EXPENSE)
        val latest = listOf(
            TransactionWithCategory(Transaction(3L, 1L, 300L, "Dinner", 3000L), category),
            TransactionWithCategory(Transaction(2L, 1L, 200L, "Lunch", 2000L), category),
            TransactionWithCategory(Transaction(1L, 1L, 100L, "Coffee", 1000L), category)
        )
        val repository: TransactionRepository = mockk()
        every { repository.getThreeLatestTransactions() } returns flowOf(latest)
        val useCase = GetThreeLatestTransactionsUseCase(repository)

        useCase().test {
            assertEquals(latest, awaitItem())
            awaitComplete()
        }
    }
}
