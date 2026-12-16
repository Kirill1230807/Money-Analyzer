package com.kyryloandroid.moneyanalyzer.data.repository.impl

import com.kyryloandroid.moneyanalyzer.data.local.dao.CategoryDao
import com.kyryloandroid.moneyanalyzer.data.local.entity.category.toDomain
import com.kyryloandroid.moneyanalyzer.data.local.entity.category.toEntity
import com.kyryloandroid.moneyanalyzer.data.local.helpfun.safeDbCall
import com.kyryloandroid.moneyanalyzer.domain.error.AppError
import com.kyryloandroid.moneyanalyzer.domain.error.AppResult
import com.kyryloandroid.moneyanalyzer.domain.model.category.Category
import com.kyryloandroid.moneyanalyzer.domain.model.TransactionType
import com.kyryloandroid.moneyanalyzer.domain.repository.CategoryRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject

class CategoryRepositoryImpl @Inject constructor(
    private val categoryDao: CategoryDao
) : CategoryRepository {
    override fun getCategories(): Flow<List<Category>> {
        return categoryDao.getAllCategories().map { entities ->
            entities.map { it.toDomain() }
        }
    }

    override suspend fun insertCategory(category: Category): AppResult<Long, AppError> {
        return safeDbCall {
            categoryDao.insertCategory(category.toEntity())
        }
    }

    override fun getCategoriesByType(type: TransactionType): Flow<List<Category>> {
        return categoryDao.getCategoriesByType(type).map { categories ->
            categories.map { it.toDomain() }
        }
    }

}
