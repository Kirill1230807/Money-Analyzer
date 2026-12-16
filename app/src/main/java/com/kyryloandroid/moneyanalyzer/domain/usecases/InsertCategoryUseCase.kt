package com.kyryloandroid.moneyanalyzer.domain.usecases

import com.kyryloandroid.moneyanalyzer.domain.error.AppError
import com.kyryloandroid.moneyanalyzer.domain.error.AppResult
import com.kyryloandroid.moneyanalyzer.domain.model.category.Category
import com.kyryloandroid.moneyanalyzer.domain.repository.CategoryRepository
import javax.inject.Inject

class InsertCategoryUseCase @Inject constructor(
    private val categoryRepository: CategoryRepository
) {
    suspend operator fun invoke(
        category: Category,
        existingCategories: List<Category>
    ): AppResult<Long, AppError> {
        val trimmedName = category.name.trim()
        if (trimmedName.isEmpty()) {
            return AppResult.Error(AppError.Validation.EmptyCategoryName)
        }

        val alreadyExists = existingCategories.any {
            it.type == category.type && it.name.equals(trimmedName, ignoreCase = true)
        }
        if (alreadyExists) {
            return AppResult.Error(AppError.Validation.CategoryAlreadyExists)
        }

        return categoryRepository.insertCategory(
            category.copy(name = trimmedName))
    }
}
