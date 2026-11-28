package com.messenger.kotlincoroutinespractice.domain.model.transaction

data class Transaction(
    val id: Long,
    val categoryId: Long,
    val amount: Long,
    val description: String?,
    val date: Long,
)