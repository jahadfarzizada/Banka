package com.example.banka.domain.model

import java.time.YearMonth

enum class SavingMonthStatus { PAID, SKIPPED }

data class SavingMonth(
    val month: YearMonth,
    val planned: Money,
    val extra: Money,
    val status: SavingMonthStatus,
    val note: String = ""
) {
    val total: Money
        get() = planned + extra
}

data class SavingEstimate(
    val months: Int,
    val finishMonth: YearMonth
) {
    companion object {
        fun of(amount: Money, monthly: Money, startMonth: YearMonth): SavingEstimate? {
            if (amount <= Money.Zero || monthly <= Money.Zero) return null
            val months = ((amount.minorUnits + monthly.minorUnits - 1) / monthly.minorUnits).toInt()
            return SavingEstimate(months = months, finishMonth = startMonth.plusMonths(months - 1L))
        }
    }
}

data class SavingProgress(
    val goal: SavingGoal,
    val asOf: YearMonth,
    val saved: Money,
    val months: List<SavingMonth>,
    val estimate: SavingEstimate?
) {
    val remaining: Money
        get() = maxOf(goal.target - saved, Money.Zero)

    val fraction: Float
        get() = if (goal.target <= Money.Zero) 0f
        else (saved.minorUnits.toFloat() / goal.target.minorUnits).coerceIn(0f, 1f)

    val isCompleted: Boolean
        get() = saved >= goal.target

    val isPaused: Boolean
        get() = !isCompleted && goal.isPausedIn(asOf)

    val isActive: Boolean
        get() = !isCompleted && !isPaused
}

data class SavingsOverview(val goals: List<SavingProgress> = emptyList()) {

    val totalSaved: Money
        get() = goals.map { it.saved }.sum()

    val totalTarget: Money
        get() = goals.map { it.goal.target }.sum()

    val totalRemaining: Money
        get() = goals.map { it.remaining }.sum()

    val fraction: Float
        get() = if (totalTarget <= Money.Zero) 0f
        else (totalSaved.minorUnits.toFloat() / totalTarget.minorUnits).coerceIn(0f, 1f)
}