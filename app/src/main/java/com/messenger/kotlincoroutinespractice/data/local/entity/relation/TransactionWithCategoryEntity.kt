package com.messenger.kotlincoroutinespractice.data.local.entity.relation

import androidx.room.Embedded
import androidx.room.Relation
import com.messenger.kotlincoroutinespractice.data.local.entity.category.CategoryEntity
import com.messenger.kotlincoroutinespractice.data.local.entity.category.toDomain
import com.messenger.kotlincoroutinespractice.data.local.entity.transaction.TransactionEntity
import com.messenger.kotlincoroutinespractice.data.local.entity.transaction.toDomain
import com.messenger.kotlincoroutinespractice.domain.model.transaction.TransactionWithCategory

data class TransactionWithCategoryEntity(
    @Embedded
    val transaction: TransactionEntity,

    @Relation(
        parentColumn = "categoryId",
        entityColumn = "id"
    )
    val category: CategoryEntity
)

fun TransactionWithCategoryEntity.toDomain(): TransactionWithCategory = TransactionWithCategory(
    transaction = transaction.toDomain(),
    category = category.toDomain()
)