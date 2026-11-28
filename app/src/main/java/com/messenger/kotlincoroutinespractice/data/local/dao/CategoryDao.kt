package com.messenger.kotlincoroutinespractice.data.local.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import com.messenger.kotlincoroutinespractice.data.local.entity.category.CategoryEntity
import com.messenger.kotlincoroutinespractice.domain.model.TransactionType
import kotlinx.coroutines.flow.Flow

@Dao
interface CategoryDao {
    @Insert
    suspend fun insertCategory(category: CategoryEntity): Long

    @Query("SELECT * FROM categories ORDER BY name")
    fun getAllCategories(): Flow<List<CategoryEntity>>

    @Query("SELECT * FROM categories WHERE id = :id")
    suspend fun getCategoriesById(id: Long): CategoryEntity?

    @Query("SELECT * FROM categories WHERE type = :type AND isActive = 1")
    fun getCategoriesByType(type: TransactionType): Flow<List<CategoryEntity>>

    @Query("UPDATE categories SET isActive = 0 WHERE id = :id")
    suspend fun deactivateCategory(id: Long)

    @Query("UPDATE categories SET isActive = 1 WHERE id = :id")
    suspend fun activateCategory(id: Long)
}