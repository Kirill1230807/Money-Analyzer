package com.kyryloandroid.moneyanalyzer.presentation.screen.transactionsHistory

import android.database.sqlite.SQLiteConstraintException
import android.database.sqlite.SQLiteException
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.kyryloandroid.moneyanalyzer.domain.error.AppError
import com.kyryloandroid.moneyanalyzer.domain.model.category.Category
import com.kyryloandroid.moneyanalyzer.domain.model.transaction.TransactionWithCategory
import com.kyryloandroid.moneyanalyzer.domain.usecases.GetCategoriesUseCase
import com.kyryloandroid.moneyanalyzer.domain.usecases.GetTransactionsUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import javax.inject.Inject

data class HistoryUiState(
    val transactions: List<TransactionWithCategory> = emptyList(),
    val categories: List<Category> = emptyList(),
    val isLoading: Boolean = true,
    val error: AppError? = null
)

@HiltViewModel
class TransactionHistoryViewModel @Inject constructor(
    private val getTransactionsUseCase: GetTransactionsUseCase,
    private val getCategoriesUseCase: GetCategoriesUseCase
) : ViewModel() {
    val uiState: StateFlow<HistoryUiState> =
        combine(
            getTransactionsUseCase(),
            getCategoriesUseCase()
        ) { transactions, categories ->
            HistoryUiState(
                transactions = transactions,
                categories = categories,
                isLoading = false
            )
        }.catch { exception ->
            emit(
                HistoryUiState(
                    isLoading = false,
                    error = exception.toAppError()
                )
            )
        }.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = HistoryUiState()
        )
}

fun Throwable.toAppError(): AppError = when (this) {
    is SQLiteConstraintException -> AppError.Database.ConstraintViolation
    is SQLiteException -> AppError.Database.ReadFailed
    else -> AppError.Unexpected(this)
}