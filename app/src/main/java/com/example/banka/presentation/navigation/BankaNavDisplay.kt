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
import com.example.banka.presentation.screen.expensedetail.ExpenseDetailScreen
import com.example.banka.presentation.screen.expenses.ExpensesScreen
import com.example.banka.presentation.screen.home.HomeRoute
import com.example.banka.presentation.screen.newexpense.NewExpenseRoute
import com.example.banka.presentation.screen.newexpense.NewExpenseScreen
import com.example.banka.presentation.screen.savings.SavingsScreen
import com.example.banka.presentation.screen.settings.SettingsScreen

@Composable
fun BankaNavDisplay(modifier: Modifier = Modifier) {
    val navigationState = rememberNavigationState()
    val navigator = remember(navigationState) { Navigator(navigationState) }

    val entryProvider = entryProvider<NavKey> {
        entry<BankaRoutes.Home> {
            HomeRoute(
                onNavigateToNewExpense = { navigator.navigate(BankaRoutes.NewExpense) },
                onNavigateToExpenseDetail = { id -> navigator.navigate(BankaRoutes.ExpenseDetail(id)) }
            )
        }
        entry<BankaRoutes.Expenses> { ExpensesScreen() }
        entry<BankaRoutes.Savings> { SavingsScreen() }
        entry<BankaRoutes.Settings> { SettingsScreen() }
        entry<BankaRoutes.NewExpense> {
            entry<BankaRoutes.NewExpense> {
                NewExpenseRoute(onBack = navigator::goBack)
            }
        }
        entry<BankaRoutes.ExpenseDetail> { key ->
            ExpenseDetailScreen(expenseId = key.expenseId, onBack = navigator::goBack)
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