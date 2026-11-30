package com.kyryloandroid.moneyanalyzer.data.local.entity.transaction

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import com.kyryloandroid.moneyanalyzer.data.local.entity.category.CategoryEntity
import com.kyryloandroid.moneyanalyzer.domain.model.transaction.Transaction

@Entity(
    tableName = "transactions",
    foreignKeys = [
        ForeignKey(
            entity = CategoryEntity::class,
            parentColumns = ["id"],
            childColumns = ["categoryId"],
            onDelete = ForeignKey.RESTRICT
        )
    ],
    indices = [
        Index("categoryId")
    ]
    )
data class TransactionEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val categoryId: Long,
    val amount: Long,
    val description: String?,
    val date: Long
)

fun TransactionEntity.toDomain() : Transaction {
    return Transaction(
        id = id,
        categoryId = categoryId,
        amount = amount,
        description = description,
        date = date
    )
}


fun Transaction.toEntity() : TransactionEntity {
    return TransactionEntity(
        id = id,
        categoryId = categoryId,
        amount = amount,
        description = description,
        date = date,
    )
}