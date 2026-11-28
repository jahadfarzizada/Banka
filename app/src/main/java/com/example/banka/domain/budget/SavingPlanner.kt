package com.example.banka.domain.budget

import com.example.banka.domain.model.Money
import com.example.banka.domain.model.Saving
import com.example.banka.domain.model.SavingEntryType
import com.example.banka.domain.model.SavingEstimate
import com.example.banka.domain.model.SavingMonth
import com.example.banka.domain.model.SavingMonthStatus
import com.example.banka.domain.model.SavingProgress
import com.example.banka.domain.model.sum
import java.time.YearMonth
import javax.inject.Inject
import kotlin.collections.plusAssign

class SavingPlanner @Inject constructor() {

    fun timeline(saving: Saving, until: YearMonth): List<SavingMonth> {
        val goal = saving.goal
        val deposits = saving.entries
            .filter { it.type == SavingEntryType.DEPOSIT }
            .groupBy({ it.month }, { it.amount })
            .mapValues { (_, amounts) -> amounts.sum() }
        val skippedNotes = saving.entries
            .filter { it.type == SavingEntryType.SKIP }
            .associate { it.month to it.note }

        val firstMonth = listOfNotNull(goal.startMonth, deposits.keys.minOrNull()).min()
        val months = mutableListOf<SavingMonth>()
        var saved = Money.Zero
        var cursor = firstMonth

        while (cursor <= until) {
            val extra = deposits[cursor] ?: Money.Zero
            val isSkipped = cursor in skippedNotes
            val isPlanMonth = cursor >= goal.startMonth && !goal.isPausedIn(cursor) && !isSkipped
            val planned = if (isPlanMonth) {
                minOf(goal.monthlyAmount, maxOf(goal.target - saved - extra, Money.Zero))
            } else {
                Money.Zero
            }

            if (planned > Money.Zero || extra > Money.Zero || isSkipped) {
                val status = if (isSkipped) SavingMonthStatus.SKIPPED else SavingMonthStatus.PAID
                months.add(SavingMonth(cursor, planned, extra, status, skippedNotes[cursor].orEmpty()))
            }
            saved += planned + extra
            cursor = cursor.plusMonths(1)
        }
        return months
    }

    fun progress(saving: Saving, asOf: YearMonth): SavingProgress {
        val goal = saving.goal
        val months = timeline(saving, asOf)
        val saved = months.map { it.total }.sum()
        val remaining = maxOf(goal.target - saved, Money.Zero)

        val estimate = when {
            remaining == Money.Zero -> null
            goal.isPausedIn(asOf) -> null
            else -> SavingEstimate.of(remaining, goal.monthlyAmount, maxOf(asOf.plusMonths(1), goal.startMonth))
        }
        return SavingProgress(goal, asOf, saved, months.asReversed(), estimate)
    }

    fun suggestMonthly(balance: Money): Money? {
        val major = balance.minorUnits * SUGGESTED_SHARE_PERCENT / PERCENT / MINOR_IN_MAJOR
        return Money.ofMajor(major).takeIf { major > 0 }
    }

    private companion object {
        const val SUGGESTED_SHARE_PERCENT = 20L
        const val PERCENT = 100L
        const val MINOR_IN_MAJOR = 100L
    }
}