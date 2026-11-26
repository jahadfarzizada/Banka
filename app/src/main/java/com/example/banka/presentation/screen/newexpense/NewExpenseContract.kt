package com.example.banka.presentation.screen.newexpense

import java.time.LocalDate

enum class DebtTerm {
    SHORT_TERM,
    LONG_TERM
}

enum class PaymentType {
    FIXED,
    VARIABLE
}

enum class ExpenseRecurrence {
    MONTHLY,
    ONE_TIME
}

enum class ExpenseCategory {
    CREDIT,
    PERSONAL_DEBT,
    UTILITY,
    SUBSCRIPTION,
    OTHER
}

data class NewExpenseState(
    val title: String = "",
    val iconKey: String? = null,
    val debtTerm: DebtTerm? = null,
    val paymentType: PaymentType? = null,
    val monthlyAmountInput: String = "",
    val startDate: LocalDate? = null,
    val endDate: LocalDate? = null,
    val label: String? = null,
    val recurrence: ExpenseRecurrence = ExpenseRecurrence.MONTHLY,
    val category: ExpenseCategory? = null,
    val selectedTemplateId: Long? = null,
    val monthlyPaymentDay: Int? = null,
    val isOpenEnded: Boolean = false,
    val canReschedule: Boolean = false,
    val canDeferPaymentToNextMonth: Boolean = false,
)

sealed interface NewExpenseIntent {
    data class TitleChanged(val title: String) : NewExpenseIntent
    data class IconChanged(val iconKey: String?) : NewExpenseIntent
    data class DebtTermChanged(val debtTerm: DebtTerm) : NewExpenseIntent
    data class PaymentTypeChanged(val paymentType: PaymentType) : NewExpenseIntent
    data class MonthlyAmountChanged(val input: String) : NewExpenseIntent
    data class StartDateChanged(val date: LocalDate?) : NewExpenseIntent
    data class EndDateChanged(val date: LocalDate?) : NewExpenseIntent
    data class LabelChanged(val label: String?) : NewExpenseIntent

    data object SaveClicked : NewExpenseIntent

    data class RecurrenceChanged(val recurrence: ExpenseRecurrence) : NewExpenseIntent
    data class CategoryChanged(val category: ExpenseCategory) : NewExpenseIntent
    data class TemplateChanged(val templateId: Long?) : NewExpenseIntent
    data class MonthlyPaymentDayChanged(val day: Int?) : NewExpenseIntent
    data class OpenEndedChanged(val checked: Boolean) : NewExpenseIntent
    data class CanRescheduleChanged(val checked: Boolean) : NewExpenseIntent
    data class CanDeferPaymentToNextMonthChanged(val checked: Boolean) : NewExpenseIntent
}