package com.example.banka.presentation.screen.expensedetail

import com.example.banka.domain.model.ExpenseDetail

data class ExpenseDetailState(
    val detail: ExpenseDetail? = null,
    val isLoading: Boolean = true,
    val isDeleteDialogOpen: Boolean = false,
    val isDeleting: Boolean = false
)

sealed interface ExpenseDetailIntent {
    data object EditClicked : ExpenseDetailIntent
    data object DeleteClicked : ExpenseDetailIntent
    data object DeleteDismissed : ExpenseDetailIntent
    data object DeleteConfirmed : ExpenseDetailIntent
}

sealed interface ExpenseDetailEffect {
    data object NavigateBack : ExpenseDetailEffect
    data class NavigateToEdit(val expenseId: Long) : ExpenseDetailEffect
}
