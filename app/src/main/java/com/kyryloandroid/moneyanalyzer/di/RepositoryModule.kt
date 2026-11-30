package com.kyryloandroid.moneyanalyzer.di

import com.kyryloandroid.moneyanalyzer.data.repository.impl.CategoryRepositoryImpl
import com.kyryloandroid.moneyanalyzer.data.repository.impl.TransactionRepositoryImpl
import com.kyryloandroid.moneyanalyzer.domain.repository.CategoryRepository
import com.kyryloandroid.moneyanalyzer.domain.repository.TransactionRepository
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class RepositoryModule {

    @Binds
    @Singleton
    abstract fun bindTransactionRepository(
        impl: TransactionRepositoryImpl
    ): TransactionRepository

    @Binds
    @Singleton
    abstract fun bindCategoryRepository(
        impl: CategoryRepositoryImpl
    ): CategoryRepository
}
