package com.kyryloandroid.moneyanalyzer.domain.model.category

import com.kyryloandroid.moneyanalyzer.domain.model.TransactionType


data class Category(
    val id: Long,
    val name: String,
    val icon: String?,
    val isActive: Boolean,
    val type: TransactionType
)
