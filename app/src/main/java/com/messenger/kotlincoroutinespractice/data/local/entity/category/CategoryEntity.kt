package com.messenger.kotlincoroutinespractice.data.local.entity.category

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.messenger.kotlincoroutinespractice.domain.model.category.Category
import com.messenger.kotlincoroutinespractice.domain.model.TransactionType

@Entity(tableName = "categories")
data class CategoryEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val name: String,
    val icon: String? = null,
    val isActive: Boolean = true,
    val type: TransactionType
)

fun CategoryEntity.toDomain(): Category {
    return Category(
        id = id,
        name = name,
        icon = icon,
        isActive = isActive,
        type = type
    )
}

fun Category.toEntity(): CategoryEntity {
    return CategoryEntity(
        id = id,
        name = name,
        icon = icon,
        isActive = isActive,
        type = type
    )
}