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

class GetTotalIncomeUseCaseTest {

    private lateinit var repository: TransactionRepository
    private lateinit var useCase: GetTotalIncomeUseCase

    @Before
    fun setUp() {
        repository = mockk()
        useCase = GetTotalIncomeUseCase(repository)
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
    fun `invoke returns 0 when only expense transactions exist`() = runTest {
        val expenses = listOf(
            createTx(1L, 500L, TransactionType.EXPENSE),
            createTx(2L, 1200L, TransactionType.EXPENSE)
        )
        every { repository.getTransactions() } returns flowOf(expenses)

        useCase().test {
            assertEquals(0L, awaitItem())
            awaitComplete()
        }
    }

    @Test
    fun `invoke sums only income transactions and ignores expenses`() = runTest {
        val items = listOf(
            createTx(1L, 10_000L, TransactionType.INCOME),
            createTx(2L, 2_500L, TransactionType.EXPENSE),
            createTx(3L, 5_500L, TransactionType.INCOME),
            createTx(4L, 1_000L, TransactionType.EXPENSE)
        )
        every { repository.getTransactions() } returns flowOf(items)

        useCase().test {
            assertEquals(15_500L, awaitItem())
            awaitComplete()
        }
    }

    @Test
    fun `invoke emits updated total income reactively`() = runTest {
        val flow = MutableStateFlow(
            listOf(createTx(1L, 1_000L, TransactionType.INCOME))
        )
        every { repository.getTransactions() } returns flow

        useCase().test {
            assertEquals(1_000L, awaitItem())

            flow.value = flow.value + createTx(2L, 3_000L, TransactionType.INCOME)
            assertEquals(4_000L, awaitItem())

            flow.value = flow.value + createTx(3L, 900L, TransactionType.EXPENSE)
            assertEquals(4_000L, awaitItem())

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
