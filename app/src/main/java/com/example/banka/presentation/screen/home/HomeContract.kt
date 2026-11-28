package com.example.banka.presentation.screen.home

import androidx.annotation.DrawableRes
import com.example.banka.core.ui.UiText
import com.example.banka.domain.model.BudgetSummary
import com.example.banka.domain.model.Money
import com.example.banka.domain.model.Workspace
import java.time.LocalDate
import java.time.YearMonth

data class HomeExpenseCategory(
    val label: UiText,
    @DrawableRes val iconRes: Int
)

data class HomeExpenseItem(
    val id: Long,
    val title: UiText,
    @DrawableRes val iconRes: Int,
    val date: LocalDate,
    val category: HomeExpenseCategory,
    val attributes: List<UiText>,
    val amount: Money
)

data class UnplannedExpenseForm(
    val amount: String = "",
    val note: String = ""
) {
    val parsedAmount: Money?
        get() = Money.parse(amount)

    val canSave: Boolean
        get() = parsedAmount != null
}

data class HomeState(
    val workspaceId: Long? = null,
    val workspaceName: String = "",
    val workspaces: List<Workspace> = emptyList(),
    val month: YearMonth,
    val currentMonth: YearMonth = month,
    val summary: BudgetSummary = BudgetSummary(),
    val expenses: List<HomeExpenseItem> = emptyList(),
    val unplannedForm: UnplannedExpenseForm? = null
)

sealed interface HomeIntent {
    data object UnplannedExpenseClicked : HomeIntent
    data object UnplannedExpenseDismissed : HomeIntent
    data class UnplannedAmountChanged(val value: String) : HomeIntent
    data class UnplannedNoteChanged(val value: String) : HomeIntent
    data object UnplannedExpenseSaved : HomeIntent
    data object NewExpenseClicked : HomeIntent
    data class ExpenseClicked(val expenseId: Long) : HomeIntent
    data object IncomeClicked : HomeIntent
    data class MonthSelected(val month: YearMonth) : HomeIntent
    data class WorkspaceSelected(val workspaceId: Long) : HomeIntent
    data object ManageWorkspacesClicked : HomeIntent
}

sealed interface HomeEffect {
    data object NavigateToNewExpense : HomeEffect
    data class NavigateToExpenseDetail(val expenseId: Long) : HomeEffect
    data object NavigateToIncomes : HomeEffect
    data object NavigateToSettings : HomeEffect
}