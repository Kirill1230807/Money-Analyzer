package com.kyryloandroid.moneyanalyzer.data.local.entity

import com.kyryloandroid.moneyanalyzer.data.local.entity.category.CategoryEntity
import com.kyryloandroid.moneyanalyzer.data.local.entity.category.toDomain
import com.kyryloandroid.moneyanalyzer.data.local.entity.category.toEntity
import com.kyryloandroid.moneyanalyzer.data.local.entity.relation.TransactionWithCategoryEntity
import com.kyryloandroid.moneyanalyzer.data.local.entity.relation.toDomain
import com.kyryloandroid.moneyanalyzer.data.local.entity.transaction.TransactionEntity
import com.kyryloandroid.moneyanalyzer.data.local.entity.transaction.toDomain
import com.kyryloandroid.moneyanalyzer.data.local.entity.transaction.toEntity
import com.kyryloandroid.moneyanalyzer.domain.model.TransactionType
import com.kyryloandroid.moneyanalyzer.domain.model.category.Category
import com.kyryloandroid.moneyanalyzer.domain.model.transaction.Transaction
import org.junit.Assert.assertEquals
import org.junit.Test

class EntityMappersTest {

    @Test
    fun `CategoryEntity toDomain maps all fields accurately`() {
        val entity = CategoryEntity(
            id = 7L,
            name = "Groceries",
            icon = "ic_cart",
            isActive = false,
            type = TransactionType.EXPENSE
        )

        val domain = entity.toDomain()

        assertEquals(
            Category(
                id = 7L,
                name = "Groceries",
                icon = "ic_cart",
                isActive = false,
                type = TransactionType.EXPENSE
            ),
            domain
        )
    }

    @Test
    fun `Category toEntity maps all fields including nulls accurately`() {
        val domain = Category(
            id = 12L,
            name = "Freelance",
            icon = null,
            isActive = true,
            type = TransactionType.INCOME
        )

        val entity = domain.toEntity()

        assertEquals(
            CategoryEntity(
                id = 12L,
                name = "Freelance",
                icon = null,
                isActive = true,
                type = TransactionType.INCOME
            ),
            entity
        )
    }

    @Test
    fun `TransactionEntity toDomain maps all fields accurately`() {
        val entity = TransactionEntity(
            id = 5L,
            categoryId = 2L,
            amount = 1500L,
            description = "Lunch",
            date = 1_700_000_000_000L
        )

        val domain = entity.toDomain()

        assertEquals(
            Transaction(
                id = 5L,
                categoryId = 2L,
                amount = 1500L,
                description = "Lunch",
                date = 1_700_000_000_000L
            ),
            domain
        )
    }

    @Test
    fun `Transaction toEntity maps all fields including null description`() {
        val domain = Transaction(
            id = 0L,
            categoryId = 3L,
            amount = 999L,
            description = null,
            date = 1_700_123_456_789L
        )

        val entity = domain.toEntity()

        assertEquals(
            TransactionEntity(
                id = 0L,
                categoryId = 3L,
                amount = 999L,
                description = null,
                date = 1_700_123_456_789L
            ),
            entity
        )
    }

    @Test
    fun `TransactionWithCategoryEntity toDomain maps nested transaction and category`() {
        val txEntity = TransactionEntity(
            id = 11L,
            categoryId = 4L,
            amount = 3200L,
            description = "Bonus",
            date = 5000L
        )
        val catEntity = CategoryEntity(
            id = 4L,
            name = "Work",
            icon = "ic_work",
            isActive = true,
            type = TransactionType.INCOME
        )
        val relationEntity = TransactionWithCategoryEntity(
            transaction = txEntity,
            category = catEntity
        )

        val domain = relationEntity.toDomain()

        assertEquals(txEntity.toDomain(), domain.transaction)
        assertEquals(catEntity.toDomain(), domain.category)
    }
}
