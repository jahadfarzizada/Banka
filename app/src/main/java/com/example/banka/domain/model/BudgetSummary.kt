package com.example.banka.domain.model

data class BudgetSummary(
    val income: Money = Money.Zero,
    val expenses: Money = Money.Zero,
    val savings: Money = Money.Zero,
    val carryover: Money = Money.Zero
) {
    val balance: Money
        get() = income - expenses - savings - carryover
}