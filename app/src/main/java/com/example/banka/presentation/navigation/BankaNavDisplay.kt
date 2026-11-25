package com.example.banka.presentation.navigation

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.navigation3.rememberViewModelStoreNavEntryDecorator
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.runtime.rememberNavBackStack
import androidx.navigation3.runtime.rememberSaveableStateHolderNavEntryDecorator
import androidx.navigation3.ui.NavDisplay
import com.example.banka.presentation.expensedetail.ExpenseDetailScreen
import com.example.banka.presentation.newexpense.NewExpenseScreen

import com.example.banka.presentation.screen.home.HomeRoute


@Composable
fun BankaNavDisplay(modifier: Modifier = Modifier) {
    val backStack = rememberNavBackStack(BankaRoutes.Home)

    val goBack: () -> Unit = {
        if (backStack.size > 1) {
            backStack.removeAt(backStack.lastIndex)
        }
    }

    NavDisplay(
        modifier = modifier,
        backStack = backStack,
        onBack = goBack,
        entryDecorators = listOf(
            rememberSaveableStateHolderNavEntryDecorator(),
            rememberViewModelStoreNavEntryDecorator()
        ),
        entryProvider = entryProvider {
            entry<BankaRoutes.Home> {
                HomeRoute(
                    onNavigateToNewExpense = {
                        backStack.add(BankaRoutes.NewExpense)
                    },
                    onNavigateToExpenseDetail = { expenseId ->
                        backStack.add(BankaRoutes.ExpenseDetail(expenseId))
                    }
                )
            }

            entry<BankaRoutes.NewExpense> {
                NewExpenseScreen(onBack = goBack)
            }

            entry<BankaRoutes.ExpenseDetail> { key ->
                ExpenseDetailScreen(
                    expenseId = key.expenseId,
                    onBack = goBack
                )
            }
        }
    )
}