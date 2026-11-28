package com.example.banka.presentation.screen.home

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.banka.core.ui.ObserveAsEvents
import com.example.banka.presentation.screen.home.component.BalanceCard
import com.example.banka.presentation.screen.home.component.ExpenseListCard
import com.example.banka.presentation.screen.home.component.ExpensesSectionHeader
import com.example.banka.presentation.screen.home.component.HomeHeader
import com.example.banka.presentation.screen.home.component.UnplannedExpenseSheet
import com.example.banka.presentation.screen.home.component.WorkspaceMonthBar
import com.example.banka.presentation.ui.component.BankaMonthPickerSheet
import com.example.banka.presentation.ui.theme.BankaTheme

@Composable
fun HomeRoute(
    onNavigateToNewExpense: () -> Unit,
    onNavigateToExpenseDetail: (Long) -> Unit,
    onNavigateToIncomes: () -> Unit,
    onNavigateToSettings: () -> Unit,
    viewModel: HomeViewModel = hiltViewModel()
) {
    val state by viewModel.state.collectAsStateWithLifecycle()

    ObserveAsEvents(viewModel.effect) { effect ->
        when (effect) {
            HomeEffect.NavigateToNewExpense -> onNavigateToNewExpense()
            is HomeEffect.NavigateToExpenseDetail -> onNavigateToExpenseDetail(effect.expenseId)
            HomeEffect.NavigateToSettings -> onNavigateToSettings()
            HomeEffect.NavigateToIncomes -> onNavigateToIncomes()
        }
    }

    HomeScreen(state = state, onIntent = viewModel::onIntent)
}

@Composable
fun HomeScreen(
    state: HomeState,
    onIntent: (HomeIntent) -> Unit,
    modifier: Modifier = Modifier
) {
    var isMonthPickerOpen by rememberSaveable { mutableStateOf(false) }
    Scaffold(modifier = modifier.fillMaxSize()) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentPadding = PaddingValues(
                horizontal = BankaTheme.spacing.screenMargin,
                vertical = BankaTheme.spacing.md
            ),
            verticalArrangement = Arrangement.spacedBy(BankaTheme.spacing.md)
        ) {
            item(key = "header") { HomeHeader() }
            item(key = "workspace") {
                WorkspaceMonthBar(
                    workspaceName = state.workspaceName,
                    workspaces = state.workspaces,
                    currentWorkspaceId = state.workspaceId,
                    month = state.month,
                    onWorkspaceSelect = { onIntent(HomeIntent.WorkspaceSelected(it)) },
                    onManageWorkspaces = { onIntent(HomeIntent.ManageWorkspacesClicked) },
                    onMonthClick = { isMonthPickerOpen = true }
                )
            }
            item(key = "balance") {
                BalanceCard(
                    summary = state.summary,
                    onIncomeClick = { onIntent(HomeIntent.IncomeClicked) }
                )
            }
            item(key = "expensesHeader") {
                ExpensesSectionHeader(
                    onUnplannedClick = { onIntent(HomeIntent.UnplannedExpenseClicked) },
                    onAddClick = { onIntent(HomeIntent.NewExpenseClicked) }
                )
            }
            item(key = "expenses") {
                ExpenseListCard(
                    expenses = state.expenses,
                    onExpenseClick = { id -> onIntent(HomeIntent.ExpenseClicked(id)) }
                )
            }
        }
    }

    state.unplannedForm?.let { form ->
        UnplannedExpenseSheet(
            form = form,
            onAmountChange = { onIntent(HomeIntent.UnplannedAmountChanged(it)) },
            onNoteChange = { onIntent(HomeIntent.UnplannedNoteChanged(it)) },
            onSave = { onIntent(HomeIntent.UnplannedExpenseSaved) },
            onDismiss = { onIntent(HomeIntent.UnplannedExpenseDismissed) }
        )
    }

    if (isMonthPickerOpen) {
        BankaMonthPickerSheet(
            selected = state.month,
            current = state.currentMonth,
            onSelect = {
                onIntent(HomeIntent.MonthSelected(it))
                isMonthPickerOpen = false
            },
            onDismiss = { isMonthPickerOpen = false }
        )
    }
}

@Preview(name = "Ana ekran", showBackground = true, heightDp = 900)
@Composable
private fun HomeScreenPreview() {
    BankaTheme {
        HomeScreen(state = HomePreviewData.state, onIntent = {})
    }
}

@Preview(name = "Ana ekran — boş", showBackground = true)
@Composable
private fun HomeScreenEmptyPreview() {
    BankaTheme {
        HomeScreen(state = HomePreviewData.emptyState, onIntent = {})
    }
}