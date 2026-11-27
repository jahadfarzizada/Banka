package com.example.banka.presentation.screen.newincome

import androidx.annotation.StringRes
import com.example.banka.R
import com.example.banka.domain.model.IncomeCategory
import com.example.banka.domain.model.Money
import java.time.LocalDate
import java.time.YearMonth

enum class IncomeRecurrence(@StringRes val labelRes: Int) {
    PERMANENT(R.string.income_recurrence_permanent),
    UNTIL_DATE(R.string.income_recurrence_until),
    ONE_TIME(R.string.income_recurrence_one_time)
}

data class NewIncomeState(
    val workspaceName: String = "",
    val title: String = "",
    val category: IncomeCategory = IncomeCategory.MAIN_JOB,
    val recurrence: IncomeRecurrence = IncomeRecurrence.PERMANENT,
    val amount: String = "",
    val startDate: LocalDate,
    val endDate: LocalDate,
    val isSaving: Boolean = false
) {
    val parsedAmount: Money?
        get() = Money.parse(amount)

    val isEndDateValid: Boolean
        get() = recurrence != IncomeRecurrence.UNTIL_DATE || !endDate.isBefore(startDate)

    val canSave: Boolean
        get() = parsedAmount != null && isEndDateValid && !isSaving

    companion object {
        fun initial(month: YearMonth): NewIncomeState {
            val start = month.atDay(1)
            return NewIncomeState(startDate = start, endDate = start.plusYears(1))
        }
    }
}

sealed interface NewIncomeIntent {
    data class TitleChanged(val value: String) : NewIncomeIntent
    data class CategorySelected(val category: IncomeCategory) : NewIncomeIntent
    data class RecurrenceSelected(val recurrence: IncomeRecurrence) : NewIncomeIntent
    data class AmountChanged(val value: String) : NewIncomeIntent
    data class StartDateSelected(val date: LocalDate) : NewIncomeIntent
    data class EndDateSelected(val date: LocalDate) : NewIncomeIntent
    data object SaveClicked : NewIncomeIntent
}

sealed interface NewIncomeEffect {
    data object NavigateBack : NewIncomeEffect
}