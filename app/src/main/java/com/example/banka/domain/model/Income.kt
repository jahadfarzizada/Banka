package com.example.banka.domain.model

import java.time.YearMonth

enum class IncomeCategory { MAIN_JOB, SIDE_JOB, BUSINESS, OTHER }

data class Income(
    val id: Long,
    val workspaceId: Long,
    val title: String,
    val category: IncomeCategory,
    val amount: Money,
    val schedule: Schedule
) {
    val firstMonth: YearMonth
        get() = schedule.firstMonth

    fun isActiveIn(month: YearMonth): Boolean = schedule.dateIn(month) != null
}