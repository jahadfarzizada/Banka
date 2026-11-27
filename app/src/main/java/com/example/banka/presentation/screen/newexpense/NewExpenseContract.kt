package com.example.banka.presentation.screen.newexpense

import androidx.annotation.StringRes
import com.example.banka.R
import com.example.banka.domain.model.AmountType
import com.example.banka.domain.model.ExpenseCategory
import com.example.banka.domain.model.ExpenseIcon
import com.example.banka.domain.model.ExpenseTerm
import com.example.banka.domain.model.Money
import java.time.LocalDate

enum class Recurrence(@StringRes val labelRes: Int) {
    MONTHLY(R.string.attribute_monthly),
    ONE_TIME(R.string.attribute_one_time)
}

data class NewExpenseState(
    val workspaceName: String = "",
    val title: String = "",
    val icon: ExpenseIcon = ExpenseIcon.PHONE,
    val category: ExpenseCategory = ExpenseCategory.CREDIT,
    val recurrence: Recurrence = Recurrence.MONTHLY,
    val term: ExpenseTerm = ExpenseTerm.SHORT,
    val amount: String = "",
    val amountType: AmountType = AmountType.FIXED,
    val startDate: LocalDate,
    val paymentDay: Int,
    val endDate: LocalDate,
    val isOpenEnded: Boolean = false,
    val isSaving: Boolean = false
) {
    val parsedAmount: Money?
        get() = Money.parse(amount)

    val isEndDateValid: Boolean
        get() = recurrence == Recurrence.ONE_TIME || isOpenEnded || !endDate.isBefore(startDate)

    val canSave: Boolean
        get() = title.isNotBlank() && parsedAmount != null && isEndDateValid && !isSaving

    companion object {
        val SelectableCategories: List<ExpenseCategory> =
            ExpenseCategory.entries - ExpenseCategory.UNPLANNED

        fun initial(today: LocalDate) = NewExpenseState(
            startDate = today,
            paymentDay = today.dayOfMonth,
            endDate = today.plusYears(1)
        )
    }
}

sealed interface NewExpenseIntent {
    data class TitleChanged(val value: String) : NewExpenseIntent
    data class IconSelected(val icon: ExpenseIcon) : NewExpenseIntent
    data class CategorySelected(val category: ExpenseCategory) : NewExpenseIntent
    data class RecurrenceSelected(val recurrence: Recurrence) : NewExpenseIntent
    data class TermSelected(val term: ExpenseTerm) : NewExpenseIntent
    data class AmountChanged(val value: String) : NewExpenseIntent
    data class AmountTypeSelected(val type: AmountType) : NewExpenseIntent
    data class StartDateSelected(val date: LocalDate) : NewExpenseIntent
    data class EndDateSelected(val date: LocalDate) : NewExpenseIntent
    data class PaymentDaySelected(val day: Int) : NewExpenseIntent
    data class OpenEndedChanged(val value: Boolean) : NewExpenseIntent
    data object SaveClicked : NewExpenseIntent
}

sealed interface NewExpenseEffect {
    data object NavigateBack : NewExpenseEffect
}