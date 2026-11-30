package com.kyryloandroid.moneyanalyzer.domain.model.transaction

import com.kyryloandroid.moneyanalyzer.domain.model.category.Category

data class TransactionWithCategory(
    val transaction: Transaction,
    val category: Category
)
