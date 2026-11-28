package com.example.banka.domain.model

import java.time.LocalDate
import java.time.YearMonth

enum class SavingIcon { CAR, FLIGHT, HOME, SHIELD, SCHOOL, DIAMOND, CELEBRATION }

enum class SavingEntryType { DEPOSIT, SKIP }

data class SavingGoal(
    val id: Long,
    val workspaceId: Long,
    val title: String,
    val icon: SavingIcon,
    val note: String,
    val target: Money,
    val monthlyAmount: Money,
    val startDate: LocalDate,
    val pausedFrom: YearMonth? = null
) {
    val startMonth: YearMonth
        get() = YearMonth.from(startDate)

    fun isPausedIn(month: YearMonth): Boolean = pausedFrom != null && month >= pausedFrom
}

data class SavingEntry(
    val id: Long,
    val savingId: Long,
    val type: SavingEntryType,
    val date: LocalDate,
    val amount: Money,
    val note: String
) {
    val month: YearMonth
        get() = YearMonth.from(date)
}

data class Saving(
    val goal: SavingGoal,
    val entries: List<SavingEntry>
)