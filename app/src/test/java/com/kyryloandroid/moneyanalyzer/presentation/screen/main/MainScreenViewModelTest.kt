package com.kyryloandroid.moneyanalyzer.presentation.screen.main

import app.cash.turbine.test
import com.kyryloandroid.moneyanalyzer.domain.error.AppError
import com.kyryloandroid.moneyanalyzer.domain.error.AppResult
import com.kyryloandroid.moneyanalyzer.domain.model.TransactionType
import com.kyryloandroid.moneyanalyzer.domain.model.category.Category
import com.kyryloandroid.moneyanalyzer.domain.model.transaction.Transaction
import com.kyryloandroid.moneyanalyzer.domain.model.transaction.TransactionWithCategory
import com.kyryloandroid.moneyanalyzer.domain.repository.CategoryRepository
import com.kyryloandroid.moneyanalyzer.domain.repository.TransactionRepository
import com.kyryloandroid.moneyanalyzer.domain.usecases.GetCategoriesUseCase
import com.kyryloandroid.moneyanalyzer.domain.usecases.GetThreeLatestTransactionsUseCase
import com.kyryloandroid.moneyanalyzer.domain.usecases.GetTotalExpenseUseCase
import com.kyryloandroid.moneyanalyzer.domain.usecases.GetTotalIncomeUseCase
import com.kyryloandroid.moneyanalyzer.domain.usecases.GetTransactionsUseCase
import com.kyryloandroid.moneyanalyzer.domain.usecases.InsertCategoryUseCase
import com.kyryloandroid.moneyanalyzer.domain.usecases.InsertTransactionUseCase
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class MainScreenViewModelTest {

    private val testDispatcher = StandardTestDispatcher()

    private lateinit var categoryRepository: FakeCategoryRepository
    private lateinit var transactionRepository: FakeTransactionRepository
    private lateinit var viewModel: MainScreenViewModel

    @Before
    fun setUp() {
        Dispatchers.setMain(testDispatcher)
        categoryRepository = FakeCategoryRepository()
        transactionRepository = FakeTransactionRepository()

        viewModel = MainScreenViewModel(
            insertTransactionUseCase = InsertTransactionUseCase(transactionRepository),
            getTotalExpenseUseCase = GetTotalExpenseUseCase(transactionRepository),
            getTotalIncomeUseCase = GetTotalIncomeUseCase(transactionRepository),
            getTransactionsUseCase = GetTransactionsUseCase(transactionRepository),
            threeTransactionsUseCase = GetThreeLatestTransactionsUseCase(transactionRepository),
            getCategoriesUseCase = GetCategoriesUseCase(categoryRepository),
            insertCategoryUseCase = InsertCategoryUseCase(categoryRepository)
        )
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun `initial uiState has default empty values`() = runTest(testDispatcher) {
        assertEquals(MainUiState(), viewModel.uiState.value)
    }

    @Test
    fun `uiState combines flows and calculates balance correctly`() = runTest(testDispatcher) {
        val salaryCategory = Category(1L, "Salary", null, true, TransactionType.INCOME)
        val foodCategory = Category(2L, "Food", null, true, TransactionType.EXPENSE)
        categoryRepository.categoriesFlow.value = listOf(salaryCategory, foodCategory)

        val txs = listOf(
            TransactionWithCategory(Transaction(1L, 1L, 10_000L, "Salary", 100L), salaryCategory),
            TransactionWithCategory(Transaction(2L, 2L, 2_500L, "Groceries", 200L), foodCategory),
            TransactionWithCategory(Transaction(3L, 2L, 500L, "Coffee", 300L), foodCategory),
            TransactionWithCategory(Transaction(4L, 1L, 1_000L, "Bonus", 400L), salaryCategory)
        )
        transactionRepository.transactionsFlow.value = txs

        viewModel.uiState.test {
            skipItems(1) // initial MainUiState()
            val state = awaitItem()

            assertEquals(txs, state.transactions)
            assertEquals(listOf(salaryCategory, foodCategory), state.categories)
            assertEquals(11_000L, state.totalIncome)
            assertEquals(3_000L, state.totalExpense)
            assertEquals(8_000L, state.balance)
            assertEquals(3, state.threeLatestTransaction.size)
            assertEquals(listOf(4L, 3L, 2L), state.threeLatestTransaction.map { it.transaction.id })

            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun `show and dismiss dialog methods update visibility flags`() = runTest(testDispatcher) {
        viewModel.uiState.test {
            assertFalse(awaitItem().isAddTransactionDialogVisible)

            viewModel.showAddTransactionDialog()
            assertTrue(awaitItem().isAddTransactionDialogVisible)

            viewModel.dismissAddTransactionDialog()
            assertFalse(awaitItem().isAddTransactionDialogVisible)

            viewModel.showAddCategoryDialog()
            assertTrue(awaitItem().isAddCategoryDialogVisible)

            viewModel.dismissAddCategoryDialog()
            assertFalse(awaitItem().isAddCategoryDialogVisible)

            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun `addCategory with valid unique name inserts category, clears error, and dismisses dialog`() =
        runTest(testDispatcher) {
            viewModel.uiState.test {
                awaitItem() // initial
                viewModel.showAddCategoryDialog()
                advanceUntilIdle()
                assertTrue(expectMostRecentItem().isAddCategoryDialogVisible)

                viewModel.addCategory("Transport", TransactionType.EXPENSE)
                advanceUntilIdle()

                val latest = expectMostRecentItem()
                assertNull(latest.categoryError)
                assertFalse(latest.isAddCategoryDialogVisible)
                assertEquals(1, categoryRepository.categoriesFlow.value.size)
                assertEquals("Transport", categoryRepository.categoriesFlow.value.first().name)
                assertEquals(TransactionType.EXPENSE, categoryRepository.categoriesFlow.value.first().type)

                cancelAndIgnoreRemainingEvents()
            }
        }

    @Test
    fun `addCategory with empty name sets EmptyCategoryName error and keeps dialog open`() =
        runTest(testDispatcher) {
            viewModel.uiState.test {
                awaitItem()
                viewModel.showAddCategoryDialog()
                advanceUntilIdle()
                assertTrue(expectMostRecentItem().isAddCategoryDialogVisible)

                viewModel.addCategory("   ", TransactionType.EXPENSE)
                advanceUntilIdle()

                val state = expectMostRecentItem()
                assertEquals(AppError.Validation.EmptyCategoryName, state.categoryError)
                assertTrue(state.isAddCategoryDialogVisible)
                assertTrue(categoryRepository.categoriesFlow.value.isEmpty())

                cancelAndIgnoreRemainingEvents()
            }
        }

    @Test
    fun `addCategory with duplicate name sets CategoryAlreadyExists and subsequent valid add clears it`() =
        runTest(testDispatcher) {
            categoryRepository.categoriesFlow.value = listOf(
                Category(1L, "Food", null, true, TransactionType.EXPENSE)
            )

            viewModel.uiState.test {
                awaitItem()
                advanceUntilIdle()
                expectMostRecentItem()

                viewModel.showAddCategoryDialog()
                advanceUntilIdle()
                expectMostRecentItem()

                viewModel.addCategory("food", TransactionType.EXPENSE)
                advanceUntilIdle()

                val errorState = expectMostRecentItem()
                assertEquals(AppError.Validation.CategoryAlreadyExists, errorState.categoryError)
                assertTrue(errorState.isAddCategoryDialogVisible)

                viewModel.addCategory("Entertainment", TransactionType.EXPENSE)
                advanceUntilIdle()

                val successState = expectMostRecentItem()
                assertNull(successState.categoryError)
                assertFalse(successState.isAddCategoryDialogVisible)

                cancelAndIgnoreRemainingEvents()
            }
        }

    @Test
    fun `addCategory propagates repository error into categoryError`() = runTest(testDispatcher) {
        categoryRepository.insertResultOverride = AppResult.Error(AppError.Database.WriteFailed)

        viewModel.uiState.test {
            awaitItem()
            viewModel.showAddCategoryDialog()
            advanceUntilIdle()
            expectMostRecentItem()

            viewModel.addCategory("Health", TransactionType.EXPENSE)
            advanceUntilIdle()

            val state = expectMostRecentItem()
            assertEquals(AppError.Database.WriteFailed, state.categoryError)
            assertTrue(state.isAddCategoryDialogVisible)

            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun `addTransaction with valid input inserts transaction and dismisses dialog`() =
        runTest(testDispatcher) {
            viewModel.uiState.test {
                awaitItem()
                viewModel.showAddTransactionDialog()
                advanceUntilIdle()
                assertTrue(expectMostRecentItem().isAddTransactionDialogVisible)

                viewModel.addTransaction(amount = 450L, categoryId = 2L, description = "Lunch")
                advanceUntilIdle()

                val state = expectMostRecentItem()
                assertFalse(state.isAddTransactionDialogVisible)
                assertEquals(1, transactionRepository.insertedTransactions.size)
                val inserted = transactionRepository.insertedTransactions.single()
                assertEquals(450L, inserted.amount)
                assertEquals(2L, inserted.categoryId)
                assertEquals("Lunch", inserted.description)
                assertTrue(inserted.date > 0L)

                cancelAndIgnoreRemainingEvents()
            }
        }

    @Test
    fun `addTransaction converts blank description to null`() = runTest(testDispatcher) {
        viewModel.uiState.test {
            awaitItem()
            viewModel.addTransaction(amount = 100L, categoryId = 1L, description = "   ")
            advanceUntilIdle()

            val inserted = transactionRepository.insertedTransactions.single()
            assertNull(inserted.description)

            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun `addTransaction ignores non-positive amount or categoryId and keeps dialog open`() =
        runTest(testDispatcher) {
            viewModel.uiState.test {
                awaitItem()
                viewModel.showAddTransactionDialog()
                advanceUntilIdle()
                assertTrue(expectMostRecentItem().isAddTransactionDialogVisible)

                viewModel.addTransaction(amount = 0L, categoryId = 1L, description = "Zero")
                viewModel.addTransaction(amount = -50L, categoryId = 1L, description = "Negative")
                viewModel.addTransaction(amount = 100L, categoryId = 0L, description = "No category")
                viewModel.addTransaction(amount = 100L, categoryId = -1L, description = "Invalid category")
                advanceUntilIdle()

                assertTrue(transactionRepository.insertedTransactions.isEmpty())
                assertTrue(viewModel.uiState.value.isAddTransactionDialogVisible)

                cancelAndIgnoreRemainingEvents()
            }
        }

    private class FakeCategoryRepository : CategoryRepository {
        val categoriesFlow = MutableStateFlow<List<Category>>(emptyList())
        var insertResultOverride: AppResult<Long, AppError>? = null
        private var nextId = 100L

        override fun getCategories(): Flow<List<Category>> = categoriesFlow

        override suspend fun insertCategory(category: Category): AppResult<Long, AppError> {
            insertResultOverride?.let { return it }
            val assignedId = nextId++
            categoriesFlow.value = categoriesFlow.value + category.copy(id = assignedId)
            return AppResult.Success(assignedId)
        }

        override fun getCategoriesByType(type: TransactionType): Flow<List<Category>> =
            categoriesFlow.map { list -> list.filter { it.type == type } }
    }

    private class FakeTransactionRepository : TransactionRepository {
        val transactionsFlow = MutableStateFlow<List<TransactionWithCategory>>(emptyList())
        val insertedTransactions = mutableListOf<Transaction>()

        override fun getTransactions(): Flow<List<TransactionWithCategory>> = transactionsFlow

        override suspend fun insertTransaction(transaction: Transaction) {
            insertedTransactions.add(transaction)
        }

        override fun getThreeLatestTransactions(): Flow<List<TransactionWithCategory>> =
            transactionsFlow.map { it.sortedByDescending { item -> item.transaction.date }.take(3) }
    }
}
