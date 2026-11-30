package com.kyryloandroid.moneyanalyzer.domain.model.transaction

data class Transaction(
    val id: Long,
    val categoryId: Long,
    val amount: Long,
    val description: String?,
    val date: Long,
)