package com.kyryloandroid.moneyanalyzer.domain.usecases

import com.kyryloandroid.moneyanalyzer.domain.error.AppError
import com.kyryloandroid.moneyanalyzer.domain.error.AppResult
import com.kyryloandroid.moneyanalyzer.domain.model.TransactionType
import com.kyryloandroid.moneyanalyzer.domain.model.category.Category
import com.kyryloandroid.moneyanalyzer.domain.repository.CategoryRepository
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

class InsertCategoryUseCaseTest {

    private lateinit var categoryRepository: CategoryRepository
    private lateinit var useCase: InsertCategoryUseCase

    @Before
    fun setUp() {
        categoryRepository = mockk()
        useCase = InsertCategoryUseCase(categoryRepository)
    }

    @Test
    fun `invoke returns EmptyCategoryName when name is empty`() = runTest {
        val category = createCategory(name = "", type = TransactionType.EXPENSE)

        val result = useCase(category, emptyList())

        assertEquals(AppResult.Error(AppError.Validation.EmptyCategoryName), result)
        coVerify(exactly = 0) { categoryRepository.insertCategory(any()) }
    }

    @Test
    fun `invoke returns EmptyCategoryName when name contains only whitespace`() = runTest {
        val category = createCategory(name = "   \t\n ", type = TransactionType.INCOME)

        val result = useCase(category, emptyList())

        assertEquals(AppResult.Error(AppError.Validation.EmptyCategoryName), result)
        coVerify(exactly = 0) { categoryRepository.insertCategory(any()) }
    }

    @Test
    fun `invoke returns CategoryAlreadyExists when category with same name and type exists`() = runTest {
        val existing = listOf(createCategory(id = 1L, name = "Food", type = TransactionType.EXPENSE))
        val newCategory = createCategory(name = "Food", type = TransactionType.EXPENSE)

        val result = useCase(newCategory, existing)

        assertEquals(AppResult.Error(AppError.Validation.CategoryAlreadyExists), result)
        coVerify(exactly = 0) { categoryRepository.insertCategory(any()) }
    }

    @Test
    fun `invoke returns CategoryAlreadyExists ignoring case and surrounding whitespace`() = runTest {
        val existing = listOf(createCategory(id = 1L, name = "Продукти", type = TransactionType.EXPENSE))
        val newCategory = createCategory(name = "  продукти  ", type = TransactionType.EXPENSE)

        val result = useCase(newCategory, existing)

        assertEquals(AppResult.Error(AppError.Validation.CategoryAlreadyExists), result)
        coVerify(exactly = 0) { categoryRepository.insertCategory(any()) }
    }

    @Test
    fun `invoke inserts category when same name exists for different TransactionType`() = runTest {
        val existing = listOf(createCategory(id = 1L, name = "Bonus", type = TransactionType.EXPENSE))
        val newCategory = createCategory(name = "Bonus", type = TransactionType.INCOME)
        coEvery { categoryRepository.insertCategory(newCategory) } returns AppResult.Success(10L)

        val result = useCase(newCategory, existing)

        assertEquals(AppResult.Success(10L), result)
        coVerify(exactly = 1) { categoryRepository.insertCategory(newCategory) }
    }

    @Test
    fun `invoke inserts category and returns Success when valid and unique`() = runTest {
        val existing = listOf(createCategory(id = 1L, name = "Transport", type = TransactionType.EXPENSE))
        val newCategory = createCategory(name = "Salary", type = TransactionType.INCOME)
        coEvery { categoryRepository.insertCategory(newCategory) } returns AppResult.Success(42L)

        val result = useCase(newCategory, existing)

        assertEquals(AppResult.Success(42L), result)
        coVerify(exactly = 1) { categoryRepository.insertCategory(newCategory) }
    }

    @Test
    fun `invoke propagates repository database error`() = runTest {
        val newCategory = createCategory(name = "Rent", type = TransactionType.EXPENSE)
        coEvery { categoryRepository.insertCategory(newCategory) } returns AppResult.Error(
            AppError.Database.WriteFailed
        )

        val result = useCase(newCategory, emptyList())

        assertTrue(result is AppResult.Error)
        assertEquals(AppError.Database.WriteFailed, (result as AppResult.Error).error)
        coVerify(exactly = 1) { categoryRepository.insertCategory(newCategory) }
    }

    private fun createCategory(
        id: Long = 0L,
        name: String,
        type: TransactionType
    ) = Category(
        id = id,
        name = name,
        icon = null,
        isActive = true,
        type = type
    )
}
