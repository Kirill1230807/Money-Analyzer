package com.messenger.kotlincoroutinespractice.domain.repository

import com.messenger.kotlincoroutinespractice.domain.model.category.Category
import com.messenger.kotlincoroutinespractice.domain.model.TransactionType
import kotlinx.coroutines.flow.Flow

interface CategoryRepository {
    fun getCategories(): Flow<List<Category>>
    suspend fun insertCategory(category: Category): Long

    fun getCategoriesByType(type: TransactionType): Flow<List<Category>>
}