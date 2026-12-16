package com.kyryloandroid.moneyanalyzer.presentation.screen.main

import android.content.res.Configuration
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AddCircleOutline
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import com.kyryloandroid.moneyanalyzer.domain.model.TransactionType
import com.kyryloandroid.moneyanalyzer.domain.model.category.Category
import com.kyryloandroid.moneyanalyzer.domain.model.transaction.Transaction
import com.kyryloandroid.moneyanalyzer.domain.model.transaction.TransactionWithCategory
import com.kyryloandroid.moneyanalyzer.presentation.helpfun.toUiMessage
import com.kyryloandroid.moneyanalyzer.presentation.screen.main.components.*
import com.kyryloandroid.moneyanalyzer.presentation.ui.theme.AppTheme

@Composable
fun MainScreen(
    viewModel: MainScreenViewModel = hiltViewModel(),
    onNavigateToTransactionHistory: () -> Unit = {},
    onNavigateToSettings: () -> Unit = {}
) {
    val uiState by viewModel.uiState.collectAsState()

    MainScreenContent(
        uiState = uiState,
        onAddTransactionClick = viewModel::showAddTransactionDialog,
        onDismissTransactionDialog = viewModel::dismissAddTransactionDialog,
        onAddCategoryClick = viewModel::showAddCategoryDialog,
        onDismissCategoryDialog = viewModel::dismissAddCategoryDialog,
        onCreateCategory = viewModel::addCategory,
        onCreateTransaction = viewModel::addTransaction,
        onNavigateToSettings = onNavigateToSettings,
        onNavigateToTransactionHistory = onNavigateToTransactionHistory,
        clearCategoryError = viewModel::clearCategoryError
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainScreenContent(
    uiState: MainUiState = MainUiState(),
    onAddTransactionClick: () -> Unit = {},
    onDismissTransactionDialog: () -> Unit = {},
    onAddCategoryClick: () -> Unit = {},
    onDismissCategoryDialog: () -> Unit = {},
    onCreateCategory: (name: String, type: TransactionType) -> Unit = { _, _ -> },
    onCreateTransaction: (amount: Long, categoryId: Long, description: String?) -> Unit = { _, _, _ -> },
    onNavigateToSettings: () -> Unit,
    onNavigateToTransactionHistory: () -> Unit,
    clearCategoryError: () -> Unit
) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = "Expense Analyzer",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold
                    )
                },
                actions = {
                    IconButton(onClick = onNavigateToSettings) {
                        Icon(
                            imageVector = Icons.Default.Settings,
                            contentDescription = "Налаштування"
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = Color.Transparent,
                    scrolledContainerColor = Color.Transparent,
                    titleContentColor = MaterialTheme.colorScheme.onPrimaryContainer
                ),
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            TotalAmountCard(
                title = "Баланс",
                amount = uiState.balance
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Блок з показанням скільки грошей надійшло
                SummaryCard(
                    modifier = Modifier.weight(1f),
                    title = "Надійшло",
                    amount = uiState.totalIncome,
                    isIncome = true
                )

                // Блок з показанням скільки грошей витрачено
                SummaryCard(
                    modifier = Modifier.weight(1f),
                    title = "Витрачено",
                    amount = uiState.totalExpense,
                    isIncome = false
                )
            }

            // Кнопки для дій
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Button(
                    onClick = onAddTransactionClick,
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(
                        imageVector = Icons.Default.Add,
                        contentDescription = "Додати транзакцію",
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "Додати транзакцію",
                        style = MaterialTheme.typography.labelLarge
                    )
                }

                OutlinedButton(
                    onClick = onAddCategoryClick,
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(
                        imageVector = Icons.Default.AddCircleOutline,
                        contentDescription = "Створити категорію",
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "Створити категорію",
                        style = MaterialTheme.typography.labelLarge
                    )
                }
            }

            // Відображення останні 3 транзакції
            ThreeLatestTransactionBlock(
                transactions = uiState.threeLatestTransaction,
                onHistoryClick = onNavigateToTransactionHistory
            )
        }
    }

    // Dialog для створення категорії
    if (uiState.isAddCategoryDialogVisible) {
        AddCategoryDialog(
            onDismiss = onDismissCategoryDialog,
            onConfirm = onCreateCategory,
            errorMessage = uiState.categoryError?.toUiMessage(),
            onClearError = clearCategoryError
        )
    }

    // Dialog для додавання транзакцій
    if (uiState.isAddTransactionDialogVisible) {
        AddTransactionDialog(
            categories = uiState.categories,
            onDismiss = onDismissTransactionDialog,
            onConfirm = onCreateTransaction,
            onOpenAddCategory = {
                onDismissTransactionDialog()
                onAddCategoryClick()
            }
        )
    }
}

@Preview(
    showBackground = true,
    name = "Main Screen - Light"
)
@Composable
private fun MainScreenLightPreview() {
    val sampleCategories = listOf(
        Category(
            id = 1,
            name = "Продукти",
            icon = null,
            isActive = true,
            type = TransactionType.EXPENSE
        ),
        Category(
            id = 2,
            name = "Зарплата",
            icon = null,
            isActive = true,
            type = TransactionType.INCOME
        )
    )

    val sampleTransactions = listOf(
        TransactionWithCategory(
            transaction = Transaction(
                id = 1,
                categoryId = 2,
                amount = 15000,
                description = "Аванс за місяць",
                date = System.currentTimeMillis()
            ),
            category = sampleCategories[1]
        ),
        TransactionWithCategory(
            transaction = Transaction(
                id = 2,
                categoryId = 1,
                amount = 850,
                description = "Покупки в супермаркеті",
                date = System.currentTimeMillis() - 3600000
            ),
            category = sampleCategories[0]
        ),
        TransactionWithCategory(
            transaction = Transaction(
                id = 3,
                categoryId = 1,
                amount = 850,
                description = "Покупки в супермаркеті",
                date = System.currentTimeMillis() - 3600000
            ),
            category = sampleCategories[0]
        )
    )

    AppTheme(darkTheme = false) {
        MainScreenContent(
            uiState = MainUiState(
                transactions = sampleTransactions,
                categories = sampleCategories,
                totalIncome = 15000,
                totalExpense = 1700,
                threeLatestTransaction = sampleTransactions
            ),
            onNavigateToSettings = {},
            onNavigateToTransactionHistory = {},
            clearCategoryError = {}
        )
    }
}

@Preview(
    showBackground = true,
    uiMode = Configuration.UI_MODE_NIGHT_YES,
    name = "Main Screen - Dark"
)
@Composable
private fun MainScreenDarkPreview() {
    val sampleCategories = listOf(
        Category(
            id = 1,
            name = "Продукти",
            icon = null,
            isActive = true,
            type = TransactionType.EXPENSE
        ),
        Category(
            id = 2,
            name = "Зарплата",
            icon = null,
            isActive = true,
            type = TransactionType.INCOME
        )
    )

    val sampleTransactions = listOf(
        TransactionWithCategory(
            transaction = Transaction(
                id = 1,
                categoryId = 2,
                amount = 15000,
                description = "Аванс за місяць",
                date = System.currentTimeMillis()
            ),
            category = sampleCategories[1]
        ),
        TransactionWithCategory(
            transaction = Transaction(
                id = 2,
                categoryId = 1,
                amount = 850,
                description = "Покупки в супермаркеті",
                date = System.currentTimeMillis() - 3600000
            ),
            category = sampleCategories[0]
        ),
        TransactionWithCategory(
            transaction = Transaction(
                id = 3,
                categoryId = 1,
                amount = 850,
                description = "Покупки в супермаркеті",
                date = System.currentTimeMillis() - 3600000
            ),
            category = sampleCategories[0]
        )
    )

    AppTheme(darkTheme = true) {
        MainScreenContent(
            uiState = MainUiState(
                transactions = sampleTransactions,
                categories = sampleCategories,
                totalIncome = 15000,
                totalExpense = 1700,
                threeLatestTransaction = sampleTransactions
            ),
            onNavigateToSettings = {},
            onNavigateToTransactionHistory = {},
            clearCategoryError = {}
        )
    }
}
