package com.example.banka.domain.budget

import com.example.banka.domain.model.BudgetSummary
import com.example.banka.domain.model.Expense
import com.example.banka.domain.model.Income
import com.example.banka.domain.model.Money
import com.example.banka.domain.model.sum
import java.time.YearMonth
import javax.inject.Inject

class BudgetCalculator @Inject constructor() {

    fun summaryFor(
        month: YearMonth,
        incomes: List<Income>,
        expenses: List<Expense>
    ): BudgetSummary {
        val firstMonth = (incomes.map { it.firstMonth } + expenses.map { it.schedule.firstMonth })
            .minOrNull()
            ?: return BudgetSummary()

        var carryover = Money.Zero
        var cursor = firstMonth
        while (cursor < month) {
            val closing = monthSummary(cursor, incomes, expenses, carryover).balance
            carryover = if (closing.isNegative) -closing else Money.Zero
            cursor = cursor.plusMonths(1)
        }
        return monthSummary(month, incomes, expenses, carryover)
    }

    private fun monthSummary(
        month: YearMonth,
        incomes: List<Income>,
        expenses: List<Expense>,
        carryover: Money
    ) = BudgetSummary(
        income = incomes.filter { it.isActiveIn(month) }.map { it.amount }.sum(),
        expenses = expenses.filter { it.schedule.dateIn(month) != null }.map { it.amount }.sum(),
        carryover = carryover
    )
}