package com.kyryloandroid.moneyanalyzer.data.repository.impl

import app.cash.turbine.test
import com.kyryloandroid.moneyanalyzer.data.local.dao.TransactionDao
import com.kyryloandroid.moneyanalyzer.data.local.entity.category.CategoryEntity
import com.kyryloandroid.moneyanalyzer.data.local.entity.relation.TransactionWithCategoryEntity
import com.kyryloandroid.moneyanalyzer.data.local.entity.transaction.TransactionEntity
import com.kyryloandroid.moneyanalyzer.domain.model.TransactionType
import com.kyryloandroid.moneyanalyzer.domain.model.category.Category
import com.kyryloandroid.moneyanalyzer.domain.model.transaction.Transaction
import com.kyryloandroid.moneyanalyzer.domain.model.transaction.TransactionWithCategory
import io.mockk.coVerify
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test

class TransactionRepositoryImplTest {

    private lateinit var transactionDao: TransactionDao
    private lateinit var repository: TransactionRepositoryImpl

    @Before
    fun setUp() {
        transactionDao = mockk(relaxed = true)
        repository = TransactionRepositoryImpl(transactionDao)
    }

    @Test
    fun `getTransactions maps TransactionWithCategoryEntity flow to domain flow`() = runTest {
        val relationEntity = TransactionWithCategoryEntity(
            transaction = TransactionEntity(1L, 2L, 750L, "Coffee", 1000L),
            category = CategoryEntity(2L, "Food", null, true, TransactionType.EXPENSE)
        )
        every { transactionDao.getAllTransactionsWithCategory() } returns flowOf(listOf(relationEntity))

        repository.getTransactions().test {
            assertEquals(
                listOf(
                    TransactionWithCategory(
                        transaction = Transaction(1L, 2L, 750L, "Coffee", 1000L),
                        category = Category(2L, "Food", null, true, TransactionType.EXPENSE)
                    )
                ),
                awaitItem()
            )
            awaitComplete()
        }
    }

    @Test
    fun `getThreeLatestTransactions maps latest entities to domain flow`() = runTest {
        val entities = listOf(
            TransactionWithCategoryEntity(
                transaction = TransactionEntity(3L, 1L, 300L, null, 3000L),
                category = CategoryEntity(1L, "Salary", null, true, TransactionType.INCOME)
            ),
            TransactionWithCategoryEntity(
                transaction = TransactionEntity(2L, 1L, 200L, "Bonus", 2000L),
                category = CategoryEntity(1L, "Salary", null, true, TransactionType.INCOME)
            )
        )
        every { transactionDao.getLatestTransaction() } returns flowOf(entities)

        repository.getThreeLatestTransactions().test {
            val result = awaitItem()
            assertEquals(2, result.size)
            assertEquals(3L, result[0].transaction.id)
            assertEquals(2L, result[1].transaction.id)
            awaitComplete()
        }
    }

    @Test
    fun `insertTransaction maps domain transaction to entity and calls dao`() = runTest {
        val transaction = Transaction(
            id = 0L,
            categoryId = 5L,
            amount = 2500L,
            description = "Internet",
            date = 9999L
        )
        val expectedEntity = TransactionEntity(
            id = 0L,
            categoryId = 5L,
            amount = 2500L,
            description = "Internet",
            date = 9999L
        )

        repository.insertTransaction(transaction)

        coVerify(exactly = 1) { transactionDao.insertTransaction(expectedEntity) }
    }
}
