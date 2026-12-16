package com.kyryloandroid.moneyanalyzer.domain.usecases

import com.kyryloandroid.moneyanalyzer.domain.model.transaction.Transaction
import com.kyryloandroid.moneyanalyzer.domain.repository.TransactionRepository
import io.mockk.coVerify
import io.mockk.mockk
import kotlinx.coroutines.test.runTest
import org.junit.Test

class InsertTransactionUseCaseTest {

    @Test
    fun `invoke delegates transaction insertion to repository`() = runTest {
        val repository: TransactionRepository = mockk(relaxed = true)
        val useCase = InsertTransactionUseCase(repository)
        val transaction = Transaction(
            id = 0L,
            categoryId = 3L,
            amount = 550L,
            description = "Groceries",
            date = 1_700_000_000_000L
        )

        useCase(transaction)

        coVerify(exactly = 1) { repository.insertTransaction(transaction) }
    }
}
