package com.kyryloandroid.moneyanalyzer.domain.usecases

import app.cash.turbine.test
import com.kyryloandroid.moneyanalyzer.domain.model.TransactionType
import com.kyryloandroid.moneyanalyzer.domain.model.category.Category
import com.kyryloandroid.moneyanalyzer.domain.repository.CategoryRepository
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Test

class GetCategoriesByTypeUseCaseTest {

    @Test
    fun `invoke delegates requested type to repository and emits categories`() = runTest {
        val expenseCategories = listOf(
            Category(1L, "Food", null, true, TransactionType.EXPENSE),
            Category(2L, "Taxi", null, true, TransactionType.EXPENSE)
        )
        val incomeCategories = listOf(
            Category(3L, "Salary", null, true, TransactionType.INCOME)
        )
        val repository: CategoryRepository = mockk()
        every { repository.getCategoriesByType(TransactionType.EXPENSE) } returns flowOf(expenseCategories)
        every { repository.getCategoriesByType(TransactionType.INCOME) } returns flowOf(incomeCategories)
        val useCase = GetCategoriesByTypeUseCase(repository)

        useCase(TransactionType.EXPENSE).test {
            assertEquals(expenseCategories, awaitItem())
            awaitComplete()
        }

        useCase(TransactionType.INCOME).test {
            assertEquals(incomeCategories, awaitItem())
            awaitComplete()
        }
    }
}
