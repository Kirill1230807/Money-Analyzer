package com.messenger.kotlincoroutinespractice.domain.model.category

import com.messenger.kotlincoroutinespractice.domain.model.TransactionType


data class Category(
    val id: Long,
    val name: String,
    val icon: String?,
    val isActive: Boolean,
    val type: TransactionType
)
