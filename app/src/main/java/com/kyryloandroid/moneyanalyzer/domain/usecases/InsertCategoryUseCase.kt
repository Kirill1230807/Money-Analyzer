package com.kyryloandroid.moneyanalyzer.domain.usecases

import com.kyryloandroid.moneyanalyzer.domain.model.category.Category
import com.kyryloandroid.moneyanalyzer.domain.repository.CategoryRepository
import javax.inject.Inject

class InsertCategoryUseCase @Inject constructor(
    private val categoryRepository: CategoryRepository
) {
    suspend operator fun invoke(category: Category): Long {
        return categoryRepository.insertCategory(category)
    }
}
