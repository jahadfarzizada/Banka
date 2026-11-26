package com.example.banka.presentation.screen.newexpense

import com.example.banka.core.mvi.MviViewModel
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject

@HiltViewModel
class NewExpenseViewModel @Inject constructor() :
    MviViewModel<NewExpenseState, NewExpenseIntent, Nothing>(
        initialState = NewExpenseState()
    ) {

    override fun onIntent(intent: NewExpenseIntent) {
        when (intent) {
            is NewExpenseIntent.TitleChanged ->
                setState { copy(title = intent.title) }

            is NewExpenseIntent.IconChanged ->
                setState { copy(iconKey = intent.iconKey) }

            is NewExpenseIntent.DebtTermChanged ->
                setState { copy(debtTerm = intent.debtTerm) }

            is NewExpenseIntent.PaymentTypeChanged ->
                setState { copy(paymentType = intent.paymentType) }

            is NewExpenseIntent.MonthlyAmountChanged ->
                setState { copy(monthlyAmountInput = intent.input) }

            is NewExpenseIntent.StartDateChanged ->
                setState { copy(startDate = intent.date) }

            is NewExpenseIntent.EndDateChanged ->
                setState { copy(endDate = intent.date) }

            is NewExpenseIntent.LabelChanged ->
                setState { copy(label = intent.label) }

            is NewExpenseIntent.RecurrenceChanged -> setState {
                copy(
                    recurrence = intent.recurrence,
                    monthlyPaymentDay = if (intent.recurrence == ExpenseRecurrence.ONE_TIME) {
                        null
                    } else {
                        monthlyPaymentDay
                    }
                )
            }

            is NewExpenseIntent.CategoryChanged -> setState {
                copy(category = intent.category)
            }

            is NewExpenseIntent.TemplateChanged -> setState {
                copy(selectedTemplateId = intent.templateId)
            }

            is NewExpenseIntent.MonthlyPaymentDayChanged -> setState {
                copy(monthlyPaymentDay = intent.day)
            }

            is NewExpenseIntent.OpenEndedChanged -> setState {
                copy(
                    isOpenEnded = intent.checked,
                    endDate = if (intent.checked) null else endDate
                )
            }

            is NewExpenseIntent.CanRescheduleChanged -> setState {
                copy(canReschedule = intent.checked)
            }

            is NewExpenseIntent.CanDeferPaymentToNextMonthChanged -> setState {
                copy(canDeferPaymentToNextMonth = intent.checked)
            }

            NewExpenseIntent.SaveClicked -> Unit
        }
    }
}