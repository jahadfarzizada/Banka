package com.example.banka.presentation.screen.incomes

import com.example.banka.domain.model.Income
import com.example.banka.domain.model.Money
import com.example.banka.domain.model.sum
import java.time.YearMonth

data class IncomesState(
    val month: YearMonth,
    val incomes: List<Income> = emptyList(),
    val pendingDelete: Income? = null,
    val isLoading: Boolean = true
) {
    val monthlyTotal: Money
        get() = incomes.filter { it.isActiveIn(month) }.map { it.amount }.sum()
}

sealed interface IncomesIntent {
    data object AddClicked : IncomesIntent
    data class IncomeClicked(val incomeId: Long) : IncomesIntent
    data class DeleteClicked(val income: Income) : IncomesIntent
    data object DeleteDismissed : IncomesIntent
    data object DeleteConfirmed : IncomesIntent
}

sealed interface IncomesEffect {
    data object NavigateToNewIncome : IncomesEffect
    data class NavigateToEditIncome(val incomeId: Long) : IncomesEffect
}
