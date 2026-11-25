package com.example.banka.presentation.screen.home

data class HomeExpenseItem(
    val id: Long,
    val title: String
)

data class HomeState(
    val isUnplannedExpenseOpen: Boolean = false,
    val expenses: List<HomeExpenseItem> = emptyList()
)

sealed interface HomeIntent {
    data object UnplannedExpenseClicked : HomeIntent
    data object UnplannedExpenseDismissed : HomeIntent
    data object NewExpenseClicked : HomeIntent
    data class ExpenseClicked(val expenseId: Long) : HomeIntent
}

sealed interface HomeEffect {
    data object NavigateToNewExpense : HomeEffect
    data class NavigateToExpenseDetail(val expenseId: Long) : HomeEffect
}