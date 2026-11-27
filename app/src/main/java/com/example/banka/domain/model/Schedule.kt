package com.example.banka.domain.model

import java.time.LocalDate
import java.time.YearMonth
sealed interface Schedule {

    data class OneTime(val date: LocalDate) : Schedule

    data class Monthly(
        val startDate: LocalDate,
        val paymentDay: Int,
        val endDate: LocalDate?
    ) : Schedule

    val firstDate: LocalDate
        get() = when (this) {
            is OneTime -> date
            is Monthly -> startDate
        }

    val firstMonth: YearMonth
        get() = YearMonth.from(firstDate)

    fun dateIn(month: YearMonth): LocalDate? = when (this) {
        is OneTime -> date.takeIf { YearMonth.from(it) == month }
        is Monthly -> {
            val lastMonth = endDate?.let(YearMonth::from)
            val isActive = month >= firstMonth && (lastMonth == null || month <= lastMonth)
            if (isActive) month.atDay(paymentDay.coerceAtMost(month.lengthOfMonth())) else null
        }
    }
}