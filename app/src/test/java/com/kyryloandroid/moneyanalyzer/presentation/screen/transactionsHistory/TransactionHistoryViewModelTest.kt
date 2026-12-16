package com.kyryloandroid.moneyanalyzer.presentation.screen.transactionsHistory

import android.database.sqlite.SQLiteConstraintException
import android.database.sqlite.SQLiteException
import app.cash.turbine.test
import com.kyryloandroid.moneyanalyzer.domain.error.AppError
import com.kyryloandroid.moneyanalyzer.domain.model.TransactionType
import com.kyryloandroid.moneyanalyzer.domain.model.category.Category
import com.kyryloandroid.moneyanalyzer.domain.model.transaction.Transaction
import com.kyryloandroid.moneyanalyzer.domain.model.transaction.TransactionWithCategory
import com.kyryloandroid.moneyanalyzer.domain.usecases.GetCategoriesUseCase
import com.kyryloandroid.moneyanalyzer.domain.usecases.GetTransactionsUseCase
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertSame
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class TransactionHistoryViewModelTest {

    private val testDispatcher = StandardTestDispatcher()

    private lateinit var getTransactionsUseCase: GetTransactionsUseCase
    private lateinit var getCategoriesUseCase: GetCategoriesUseCase

    @Before
    fun setUp() {
        Dispatchers.setMain(testDispatcher)
        getTransactionsUseCase = mockk()
        getCategoriesUseCase = mockk()
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun `uiState emits loading initially and then transactions and categories`() =
        runTest(testDispatcher) {
            val category = Category(1L, "Food", null, true, TransactionType.EXPENSE)
            val txWithCat = TransactionWithCategory(
                transaction = Transaction(1L, 1L, 350L, "Dinner", 1000L),
                category = category
            )
            every { getTransactionsUseCase() } returns flowOf(listOf(txWithCat))
            every { getCategoriesUseCase() } returns flowOf(listOf(category))

            val viewModel = TransactionHistoryViewModel(getTransactionsUseCase, getCategoriesUseCase)

            viewModel.uiState.test {
                val initial = awaitItem()
                assertTrue(initial.isLoading)
                assertNull(initial.error)

                val loaded = awaitItem()
                assertFalse(loaded.isLoading)
                assertNull(loaded.error)
                assertEquals(listOf(txWithCat), loaded.transactions)
                assertEquals(listOf(category), loaded.categories)

                cancelAndIgnoreRemainingEvents()
            }
        }

    @Test
    fun `uiState catches SQLiteException and maps to ReadFailed error`() = runTest(testDispatcher) {
        val dbException = mockk<SQLiteException>(relaxed = true)
        every { getTransactionsUseCase() } returns flow { throw dbException }
        every { getCategoriesUseCase() } returns flowOf(emptyList())

        val viewModel = TransactionHistoryViewModel(getTransactionsUseCase, getCategoriesUseCase)

        viewModel.uiState.test {
            assertTrue(awaitItem().isLoading)

            val errorState = awaitItem()
            assertFalse(errorState.isLoading)
            assertEquals(AppError.Database.ReadFailed, errorState.error)

            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun `uiState catches SQLiteConstraintException and maps to ConstraintViolation error`() =
        runTest(testDispatcher) {
            val constraintException = mockk<SQLiteConstraintException>(relaxed = true)
            every { getTransactionsUseCase() } returns flowOf(emptyList())
            every { getCategoriesUseCase() } returns flow { throw constraintException }

            val viewModel = TransactionHistoryViewModel(getTransactionsUseCase, getCategoriesUseCase)

            viewModel.uiState.test {
                assertTrue(awaitItem().isLoading)

                val errorState = awaitItem()
                assertFalse(errorState.isLoading)
                assertEquals(AppError.Database.ConstraintViolation, errorState.error)

                cancelAndIgnoreRemainingEvents()
            }
        }

    @Test
    fun `uiState catches generic exception and maps to Unexpected error`() = runTest(testDispatcher) {
        val cause = IllegalStateException("Unexpected stream error")
        every { getTransactionsUseCase() } returns flow { throw cause }
        every { getCategoriesUseCase() } returns flowOf(emptyList())

        val viewModel = TransactionHistoryViewModel(getTransactionsUseCase, getCategoriesUseCase)

        viewModel.uiState.test {
            assertTrue(awaitItem().isLoading)

            val errorState = awaitItem()
            assertFalse(errorState.isLoading)
            assertTrue(errorState.error is AppError.Unexpected)
            val actualCause = (errorState.error as AppError.Unexpected).cause
            assertTrue(actualCause is IllegalStateException)
            assertEquals("Unexpected stream error", actualCause.message)

            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun `toAppError maps SQLiteConstraintException, SQLiteException, and other Throwables`() {
        val constraintException = mockk<SQLiteConstraintException>(relaxed = true)
        val sqliteException = mockk<SQLiteException>(relaxed = true)
        val generic = IllegalArgumentException("bad arg")

        assertEquals(AppError.Database.ConstraintViolation, constraintException.toAppError())
        assertEquals(AppError.Database.ReadFailed, sqliteException.toAppError())

        val unexpected = generic.toAppError()
        assertTrue(unexpected is AppError.Unexpected)
        assertSame(generic, (unexpected as AppError.Unexpected).cause)
    }
}
