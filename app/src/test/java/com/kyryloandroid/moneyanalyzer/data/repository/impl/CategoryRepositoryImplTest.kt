package com.kyryloandroid.moneyanalyzer.data.repository.impl

import android.database.sqlite.SQLiteConstraintException
import android.database.sqlite.SQLiteException
import app.cash.turbine.test
import com.kyryloandroid.moneyanalyzer.data.local.dao.CategoryDao
import com.kyryloandroid.moneyanalyzer.data.local.entity.category.CategoryEntity
import com.kyryloandroid.moneyanalyzer.domain.error.AppError
import com.kyryloandroid.moneyanalyzer.domain.error.AppResult
import com.kyryloandroid.moneyanalyzer.domain.model.TransactionType
import com.kyryloandroid.moneyanalyzer.domain.model.category.Category
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertSame
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

class CategoryRepositoryImplTest {

    private lateinit var categoryDao: CategoryDao
    private lateinit var repository: CategoryRepositoryImpl

    @Before
    fun setUp() {
        categoryDao = mockk()
        repository = CategoryRepositoryImpl(categoryDao)
    }

    @Test
    fun `getCategories maps CategoryEntity flow to Category domain flow`() = runTest {
        val entities = listOf(
            CategoryEntity(1L, "Food", null, true, TransactionType.EXPENSE),
            CategoryEntity(2L, "Salary", "ic_money", true, TransactionType.INCOME)
        )
        every { categoryDao.getAllCategories() } returns flowOf(entities)

        repository.getCategories().test {
            assertEquals(
                listOf(
                    Category(1L, "Food", null, true, TransactionType.EXPENSE),
                    Category(2L, "Salary", "ic_money", true, TransactionType.INCOME)
                ),
                awaitItem()
            )
            awaitComplete()
        }
    }

    @Test
    fun `getCategoriesByType delegates type to dao and maps entities to domain`() = runTest {
        val entities = listOf(
            CategoryEntity(3L, "Freelance", null, true, TransactionType.INCOME)
        )
        every { categoryDao.getCategoriesByType(TransactionType.INCOME) } returns flowOf(entities)

        repository.getCategoriesByType(TransactionType.INCOME).test {
            assertEquals(
                listOf(Category(3L, "Freelance", null, true, TransactionType.INCOME)),
                awaitItem()
            )
            awaitComplete()
        }
    }

    @Test
    fun `insertCategory maps domain to entity and returns Success with inserted id`() = runTest {
        val category = Category(0L, "Transport", "ic_bus", true, TransactionType.EXPENSE)
        val expectedEntity = CategoryEntity(0L, "Transport", "ic_bus", true, TransactionType.EXPENSE)
        coEvery { categoryDao.insertCategory(expectedEntity) } returns 99L

        val result = repository.insertCategory(category)

        assertEquals(AppResult.Success(99L), result)
        coVerify(exactly = 1) { categoryDao.insertCategory(expectedEntity) }
    }

    @Test
    fun `insertCategory returns ConstraintViolation when dao throws SQLiteConstraintException`() = runTest {
        val category = Category(0L, "Duplicate", null, true, TransactionType.EXPENSE)
        coEvery { categoryDao.insertCategory(any()) } throws mockk<SQLiteConstraintException>(relaxed = true)

        val result = repository.insertCategory(category)

        assertEquals(AppResult.Error(AppError.Database.ConstraintViolation), result)
    }

    @Test
    fun `insertCategory returns WriteFailed when dao throws SQLiteException`() = runTest {
        val category = Category(0L, "Rent", null, true, TransactionType.EXPENSE)
        coEvery { categoryDao.insertCategory(any()) } throws mockk<SQLiteException>(relaxed = true)

        val result = repository.insertCategory(category)

        assertEquals(AppResult.Error(AppError.Database.WriteFailed), result)
    }

    @Test
    fun `insertCategory returns Unexpected when dao throws generic RuntimeException`() = runTest {
        val category = Category(0L, "Rent", null, true, TransactionType.EXPENSE)
        val cause = RuntimeException("Disk error")
        coEvery { categoryDao.insertCategory(any()) } throws cause

        val result = repository.insertCategory(category)

        assertTrue(result is AppResult.Error)
        val error = (result as AppResult.Error).error
        assertTrue(error is AppError.Unexpected)
        assertSame(cause, (error as AppError.Unexpected).cause)
    }
}
