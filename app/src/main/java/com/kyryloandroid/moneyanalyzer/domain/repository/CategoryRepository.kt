package com.kyryloandroid.moneyanalyzer.domain.repository

import com.kyryloandroid.moneyanalyzer.domain.error.AppError
import com.kyryloandroid.moneyanalyzer.domain.error.AppResult
import com.kyryloandroid.moneyanalyzer.domain.model.category.Category
import com.kyryloandroid.moneyanalyzer.domain.model.TransactionType
import kotlinx.coroutines.flow.Flow

interface CategoryRepository {
    fun getCategories(): Flow<List<Category>>
    suspend fun insertCategory(category: Category): AppResult<Long, AppError>

    fun getCategoriesByType(type: TransactionType): Flow<List<Category>>
}