package com.kyryloandroid.moneyanalyzer.domain.usecases

import app.cash.turbine.test
import com.kyryloandroid.moneyanalyzer.domain.model.TransactionType
import com.kyryloandroid.moneyanalyzer.domain.model.category.Category
import com.kyryloandroid.moneyanalyzer.domain.model.transaction.Transaction
import com.kyryloandroid.moneyanalyzer.domain.model.transaction.TransactionWithCategory
import com.kyryloandroid.moneyanalyzer.domain.repository.TransactionRepository
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test

class GetTotalSumUseCaseTest {

    private lateinit var repository: TransactionRepository
    private lateinit var useCase: GetTotalSumUseCase

    @Before
    fun setUp() {
        repository = mockk()
        useCase = GetTotalSumUseCase(repository)
    }

    @Test
    fun `invoke returns 0 when transaction list is empty`() = runTest {
        every { repository.getTransactions() } returns flowOf(emptyList())

        useCase().test {
            assertEquals(0L, awaitItem())
            awaitComplete()
        }
    }

    @Test
    fun `invoke returns positive balance when income exceeds expense`() = runTest {
        val items = listOf(
            createTx(1L, 5_000L, TransactionType.INCOME),
            createTx(2L, 1_500L, TransactionType.EXPENSE),
            createTx(3L, 2_000L, TransactionType.INCOME),
            createTx(4L, 500L, TransactionType.EXPENSE)
        )
        every { repository.getTransactions() } returns flowOf(items)

        useCase().test {
            assertEquals(5_000L, awaitItem())
            awaitComplete()
        }
    }

    @Test
    fun `invoke returns negative balance when expense exceeds income`() = runTest {
        val items = listOf(
            createTx(1L, 1_000L, TransactionType.INCOME),
            createTx(2L, 2_500L, TransactionType.EXPENSE)
        )
        every { repository.getTransactions() } returns flowOf(items)

        useCase().test {
            assertEquals(-1_500L, awaitItem())
            awaitComplete()
        }
    }

    @Test
    fun `invoke returns 0 when income equals expense`() = runTest {
        val items = listOf(
            createTx(1L, 3_000L, TransactionType.INCOME),
            createTx(2L, 1_000L, TransactionType.EXPENSE),
            createTx(3L, 2_000L, TransactionType.EXPENSE)
        )
        every { repository.getTransactions() } returns flowOf(items)

        useCase().test {
            assertEquals(0L, awaitItem())
            awaitComplete()
        }
    }

    @Test
    fun `invoke updates balance reactively on new transactions`() = runTest {
        val flow = MutableStateFlow(
            listOf(createTx(1L, 2_000L, TransactionType.INCOME))
        )
        every { repository.getTransactions() } returns flow

        useCase().test {
            assertEquals(2_000L, awaitItem())

            flow.value = flow.value + createTx(2L, 3_500L, TransactionType.EXPENSE)
            assertEquals(-1_500L, awaitItem())

            flow.value = flow.value + createTx(3L, 4_000L, TransactionType.INCOME)
            assertEquals(2_500L, awaitItem())

            cancelAndIgnoreRemainingEvents()
        }
    }

    private fun createTx(id: Long, amount: Long, type: TransactionType) = TransactionWithCategory(
        transaction = Transaction(
            id = id,
            categoryId = id,
            amount = amount,
            description = null,
            date = 1000L
        ),
        category = Category(
            id = id,
            name = "Cat $id",
            icon = null,
            isActive = true,
            type = type
        )
    )
}
