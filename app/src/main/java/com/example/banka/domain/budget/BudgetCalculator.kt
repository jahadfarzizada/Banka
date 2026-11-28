package com.example.banka.domain.budget

import com.example.banka.domain.model.BudgetSummary
import com.example.banka.domain.model.Expense
import com.example.banka.domain.model.Income
import com.example.banka.domain.model.Money
import com.example.banka.domain.model.Saving
import com.example.banka.domain.model.sum
import java.time.YearMonth
import javax.inject.Inject

class BudgetCalculator @Inject constructor(
    private val savingPlanner: SavingPlanner
) {

    fun summaryFor(
        month: YearMonth,
        incomes: List<Income>,
        expenses: List<Expense>,
        savings: List<Saving>
    ): BudgetSummary {
        val savingsByMonth = savings
            .flatMap { savingPlanner.timeline(it, month) }
            .groupBy({ it.month }, { it.total })
            .mapValues { (_, amounts) -> amounts.sum() }

        val trackingStart = incomes.minOfOrNull { it.firstMonth }

        var carryover = Money.Zero
        if (trackingStart != null) {
            var cursor: YearMonth = trackingStart
            while (cursor < month) {
                val closing = monthSummary(cursor, incomes, expenses, savingsByMonth, carryover).balance
                carryover = if (closing.isNegative) -closing else Money.Zero
                cursor = cursor.plusMonths(1)
            }
        }
        return monthSummary(month, incomes, expenses, savingsByMonth, carryover)
    }

    private fun monthSummary(
        month: YearMonth,
        incomes: List<Income>,
        expenses: List<Expense>,
        savingsByMonth: Map<YearMonth, Money>,
        carryover: Money
    ) = BudgetSummary(
        income = incomes.filter { it.isActiveIn(month) }.map { it.amount }.sum(),
        expenses = expenses.filter { it.schedule.dateIn(month) != null }.map { it.amount }.sum(),
        savings = savingsByMonth[month] ?: Money.Zero,
        carryover = carryover
    )
}