package com.example.banka.presentation.navigation

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.navigation3.runtime.NavKey
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.ui.NavDisplay
import com.example.banka.presentation.screen.expensedetail.ExpenseDetailRoute
import com.example.banka.presentation.screen.expenses.ExpensesRoute
import com.example.banka.presentation.screen.home.HomeRoute
import com.example.banka.presentation.screen.incomes.IncomesRoute
import com.example.banka.presentation.screen.newexpense.NewExpenseRoute
import com.example.banka.presentation.screen.newincome.NewIncomeRoute
import com.example.banka.presentation.screen.savings.SavingsRoute
import com.example.banka.presentation.screen.savings.SavingsScreen
import com.example.banka.presentation.screen.settings.SettingsRoute
import com.example.banka.presentation.screen.settings.SettingsScreen
import com.example.banka.presentation.screen.newsaving.NewSavingRoute
import com.example.banka.presentation.screen.savingdetail.SavingDetailRoute

@Composable
fun BankaNavDisplay(modifier: Modifier = Modifier) {
    val navigationState = rememberNavigationState()
    val navigator = remember(navigationState) { Navigator(navigationState) }

    val openExpenseDetail: (Long) -> Unit = { id -> navigator.navigate(BankaRoutes.ExpenseDetail(id)) }

    val entryProvider = entryProvider<NavKey> {
        entry<BankaRoutes.Home> {
            HomeRoute(
                onNavigateToNewExpense = { navigator.navigate(BankaRoutes.NewExpense) },
                onNavigateToExpenseDetail = openExpenseDetail,
                onNavigateToIncomes = { navigator.navigate(BankaRoutes.Incomes) },
                onNavigateToSettings = { navigator.navigate(BankaRoutes.Settings) }

            )
        }
        entry<BankaRoutes.Incomes> {
            IncomesRoute(
                onNavigateToNewIncome = { navigator.navigate(BankaRoutes.NewIncome) },
                onNavigateToEditIncome = { id -> navigator.navigate(BankaRoutes.EditIncome(id)) }
            )
        }
        entry<BankaRoutes.Expenses> {
            ExpensesRoute(
                onNavigateToNewExpense = { navigator.navigate(BankaRoutes.NewExpense) },
                onNavigateToExpenseDetail = openExpenseDetail
            )
        }
        entry<BankaRoutes.Savings> {
            SavingsRoute(
                onNavigateToNewSaving = { navigator.navigate(BankaRoutes.NewSaving) },
                onNavigateToSaving = { id -> navigator.navigate(BankaRoutes.SavingDetail(id)) }
            )
        }
        entry<BankaRoutes.NewSaving> {
            NewSavingRoute(onBack = navigator::goBack)
        }
        entry<BankaRoutes.EditSaving> { key ->
            NewSavingRoute(onBack = navigator::goBack, savingId = key.savingId)
        }
        entry<BankaRoutes.SavingDetail> { key ->
            SavingDetailRoute(
                savingId = key.savingId,
                onBack = navigator::goBack,
                onEdit = { id -> navigator.navigate(BankaRoutes.EditSaving(id)) }
            )
        }
        entry<BankaRoutes.Settings> { SettingsRoute() }
        entry<BankaRoutes.NewExpense> {
            NewExpenseRoute(onBack = navigator::goBack)
        }
        entry<BankaRoutes.EditExpense> { key ->
            NewExpenseRoute(onBack = navigator::goBack, expenseId = key.expenseId)
        }
        entry<BankaRoutes.ExpenseDetail> { key ->
            ExpenseDetailRoute(
                expenseId = key.expenseId,
                onBack = navigator::goBack,
                onEdit = { id -> navigator.navigate(BankaRoutes.EditExpense(id)) }
            )
        }
        entry<BankaRoutes.NewIncome> {
            NewIncomeRoute(onBack = navigator::goBack)
        }
        entry<BankaRoutes.EditIncome> { key ->
            NewIncomeRoute(onBack = navigator::goBack, incomeId = key.incomeId)
        }
    }

    Scaffold(
        modifier = modifier,
        contentWindowInsets = WindowInsets(0),
        bottomBar = {
            AnimatedVisibility(
                visible = navigationState.isAtTopLevel,
                enter = slideInVertically { it },
                exit = slideOutVertically { it }
            ) {
                BankaBottomBar(
                    selected = navigationState.currentDestination,
                    onSelect = navigator::selectTab
                )
            }
        }
    ) { innerPadding ->
        NavDisplay(
            entries = navigationState.toDecoratedEntries(entryProvider),
            onBack = navigator::goBack,
            modifier = Modifier
                .padding(innerPadding)
                .consumeWindowInsets(innerPadding)
        )
    }
}
