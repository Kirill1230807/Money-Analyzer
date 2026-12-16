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

class GetCategoriesUseCaseTest {

    @Test
    fun `invoke returns flow of categories from repository`() = runTest {
        val categories = listOf(
            Category(1L, "Salary", null, true, TransactionType.INCOME),
            Category(2L, "Food", "icon_food", true, TransactionType.EXPENSE)
        )
        val repository: CategoryRepository = mockk()
        every { repository.getCategories() } returns flowOf(emptyList(), categories)
        val useCase = GetCategoriesUseCase(repository)

        useCase().test {
            assertEquals(emptyList<Category>(), awaitItem())
            assertEquals(categories, awaitItem())
            awaitComplete()
        }
    }
}
