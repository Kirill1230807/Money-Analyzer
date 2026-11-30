package com.kyryloandroid.moneyanalyzer.data.local.entity.relation

import androidx.room.Embedded
import androidx.room.Relation
import com.kyryloandroid.moneyanalyzer.data.local.entity.category.CategoryEntity
import com.kyryloandroid.moneyanalyzer.data.local.entity.category.toDomain
import com.kyryloandroid.moneyanalyzer.data.local.entity.transaction.TransactionEntity
import com.kyryloandroid.moneyanalyzer.data.local.entity.transaction.toDomain
import com.kyryloandroid.moneyanalyzer.domain.model.transaction.TransactionWithCategory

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