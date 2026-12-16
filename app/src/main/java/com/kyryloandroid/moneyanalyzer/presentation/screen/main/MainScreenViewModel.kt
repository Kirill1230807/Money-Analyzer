package com.kyryloandroid.moneyanalyzer.presentation.screen.main

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.kyryloandroid.moneyanalyzer.domain.error.AppError
import com.kyryloandroid.moneyanalyzer.domain.error.AppResult
import com.kyryloandroid.moneyanalyzer.domain.model.TransactionType
import com.kyryloandroid.moneyanalyzer.domain.model.category.Category
import com.kyryloandroid.moneyanalyzer.domain.model.transaction.Transaction
import com.kyryloandroid.moneyanalyzer.domain.model.transaction.TransactionWithCategory
import com.kyryloandroid.moneyanalyzer.domain.usecases.GetCategoriesUseCase
import com.kyryloandroid.moneyanalyzer.domain.usecases.GetThreeLatestTransactionsUseCase
import com.kyryloandroid.moneyanalyzer.domain.usecases.GetTotalExpenseUseCase
import com.kyryloandroid.moneyanalyzer.domain.usecases.GetTotalIncomeUseCase
import com.kyryloandroid.moneyanalyzer.domain.usecases.GetTransactionsUseCase
import com.kyryloandroid.moneyanalyzer.domain.usecases.InsertCategoryUseCase
import com.kyryloandroid.moneyanalyzer.domain.usecases.InsertTransactionUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject
import kotlin.coroutines.cancellation.CancellationException

data class MainUiState(
    val transactions: List<TransactionWithCategory> = emptyList(),
    val categories: List<Category> = emptyList(),
    val totalIncome: Long = 0L,
    val totalExpense: Long = 0L,
    val balance: Long = 0L,
    val isAddTransactionDialogVisible: Boolean = false,
    val isAddCategoryDialogVisible: Boolean = false,
    val threeLatestTransaction: List<TransactionWithCategory> = emptyList(),
    val categoryError: AppError? = null
)

@HiltViewModel
class MainScreenViewModel @Inject constructor(
    private val insertTransactionUseCase: InsertTransactionUseCase,
    private val getTotalExpenseUseCase: GetTotalExpenseUseCase,
    private val getTotalIncomeUseCase: GetTotalIncomeUseCase,
    private val getTransactionsUseCase: GetTransactionsUseCase,
    private val threeTransactionsUseCase: GetThreeLatestTransactionsUseCase,
    private val getCategoriesUseCase: GetCategoriesUseCase,
    private val insertCategoryUseCase: InsertCategoryUseCase
) : ViewModel() {

    private val isAddTransactionDialogVisible = MutableStateFlow(false)
    private val isAddCategoryDialogVisible = MutableStateFlow(false)

    private val categoryError = MutableStateFlow<AppError?>(null)

    val uiState: StateFlow<MainUiState> = combine(
        getTransactionsUseCase(),
        getCategoriesUseCase(),
        getTotalIncomeUseCase(),
        getTotalExpenseUseCase(),
        combine(
            threeTransactionsUseCase(),
            combine(
                isAddTransactionDialogVisible,
                isAddCategoryDialogVisible,
                categoryError
            ) { tx, cat, catError -> Triple(tx, cat, catError) }
        ) { latest, dialog -> latest to dialog }
    ) { transactions, categories, totalIncome, totalExpense, extra ->

        val (latestTransaction, dialogs) = extra
        val (isAddTxVisible, isAddCatVisible, catError) = dialogs
        MainUiState(
            transactions = transactions,
            categories = categories,
            totalIncome = totalIncome,
            totalExpense = totalExpense,
            balance = totalIncome - totalExpense,
            isAddTransactionDialogVisible = isAddTxVisible,
            isAddCategoryDialogVisible = isAddCatVisible,
            threeLatestTransaction = latestTransaction,
            categoryError = catError
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = MainUiState()
    )

    fun showAddTransactionDialog() {
        isAddTransactionDialogVisible.value = true
    }

    fun dismissAddTransactionDialog() {
        isAddTransactionDialogVisible.value = false
    }

    fun showAddCategoryDialog() {
        categoryError.value = null
        isAddCategoryDialogVisible.value = true
    }

    fun dismissAddCategoryDialog() {
        categoryError.value = null
        isAddCategoryDialogVisible.value = false
    }

    fun clearCategoryError() {
        categoryError.value = null
    }

    fun addCategory(name: String, type: TransactionType) {
        viewModelScope.launch {
            val result = insertCategoryUseCase(
                Category(
                    id = 0,
                    name = name,
                    icon = null,
                    isActive = true,
                    type = type
                ),
                existingCategories = uiState.value.categories
            )
            when (result) {
                is AppResult.Success -> {
                    categoryError.value = null
                    dismissAddCategoryDialog()
                }
                is AppResult.Error -> {
                    categoryError.value = result.error
                }
            }
        }
    }

    fun addTransaction(
        amount: Long,
        categoryId: Long,
        description: String?
    ) {
        if (amount <= 0 || categoryId <= 0) return
        viewModelScope.launch {
            insertTransactionUseCase(
                Transaction(
                    id = 0,
                    categoryId = categoryId,
                    amount = amount,
                    description = description?.ifBlank { null },
                    date = System.currentTimeMillis()
                )
            )
            dismissAddTransactionDialog()
        }
    }
}
