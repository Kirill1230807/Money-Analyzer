package com.messenger.kotlincoroutinespractice.domain.model.transaction

import com.messenger.kotlincoroutinespractice.domain.model.category.Category

data class TransactionWithCategory(
    val transaction: Transaction,
    val category: Category
)
