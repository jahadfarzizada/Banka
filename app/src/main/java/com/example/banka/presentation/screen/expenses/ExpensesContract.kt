package com.example.banka.presentation.screen.expenses

import com.example.banka.domain.model.BudgetSummary
import com.example.banka.domain.model.ExpenseCategory
import com.example.banka.domain.model.ExpenseOccurrence
import com.example.banka.domain.model.Money
import com.example.banka.domain.model.sum
import java.time.LocalDate
import java.time.YearMonth
import kotlin.math.roundToInt

private const val PERCENT = 100

data class ExpensesState(
    val month: YearMonth,
    val today: LocalDate,
    val summary: BudgetSummary = BudgetSummary(),
    val expenses: List<ExpenseOccurrence> = emptyList(),
    val selectedCategory: ExpenseCategory? = null,
    val isLoading: Boolean = true
) {
    val categories: List<ExpenseCategory>
        get() = expenses.map { it.expense.category }.distinct()

    val visibleExpenses: List<ExpenseOccurrence>
        get() = selectedCategory
            ?.let { category -> expenses.filter { it.expense.category == category } }
            ?: expenses

    val budget: Money
        get() = summary.income - summary.carryover

    val actual: Money
        get() = expenses.filterNot { it.date.isAfter(today) }.map { it.expense.amount }.sum()

    val planned: Money
        get() = expenses.filter { it.date.isAfter(today) }.map { it.expense.amount }.sum()

    val usedFraction: Float
        get() = when {
            budget.minorUnits > 0 ->
                (summary.expenses.minorUnits.toFloat() / budget.minorUnits).coerceIn(0f, 1f)
            summary.expenses.minorUnits > 0 -> 1f
            else -> 0f
        }

    val usedPercent: Int
        get() = (usedFraction * PERCENT).roundToInt()

    fun isUpcoming(occurrence: ExpenseOccurrence): Boolean = occurrence.date.isAfter(today)
}

sealed interface ExpensesIntent {
    data object PreviousMonthClicked : ExpensesIntent
    data object NextMonthClicked : ExpensesIntent
    data class CategorySelected(val category: ExpenseCategory?) : ExpensesIntent
    data object AddExpenseClicked : ExpensesIntent
    data class ExpenseClicked(val expenseId: Long) : ExpensesIntent
    data class MonthSelected(val month: YearMonth) : ExpensesIntent
}

sealed interface ExpensesEffect {
    data object NavigateToNewExpense : ExpensesEffect
    data class NavigateToExpenseDetail(val expenseId: Long) : ExpensesEffect
}