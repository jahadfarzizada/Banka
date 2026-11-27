package com.example.banka.presentation.screen.newexpense

import androidx.lifecycle.viewModelScope
import com.example.banka.core.mvi.MviViewModel
import com.example.banka.domain.model.Expense
import com.example.banka.domain.model.Schedule
import com.example.banka.domain.model.Money
import com.example.banka.domain.usecase.AddExpenseUseCase
import com.example.banka.domain.usecase.ObserveCurrentWorkspaceUseCase
import com.example.banka.presentation.ui.format.isValidAmountInput
import dagger.hilt.android.lifecycle.HiltViewModel
import java.time.Clock
import java.time.LocalDate
import javax.inject.Inject
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.launch

@HiltViewModel
class NewExpenseViewModel @Inject constructor(
    observeCurrentWorkspace: ObserveCurrentWorkspaceUseCase,
    private val addExpense: AddExpenseUseCase,
    clock: Clock
) : MviViewModel<NewExpenseState, NewExpenseIntent, NewExpenseEffect>(
    initialState = NewExpenseState.initial(LocalDate.now(clock))
) {
    init {
        observeCurrentWorkspace()
            .onEach { workspace -> setState { copy(workspaceName = workspace.name) } }
            .launchIn(viewModelScope)
    }

    override fun onIntent(intent: NewExpenseIntent) {
        when (intent) {
            is NewExpenseIntent.TitleChanged -> setState { copy(title = intent.value.take(MAX_TITLE_LENGTH)) }
            is NewExpenseIntent.IconSelected -> setState { copy(icon = intent.icon) }
            is NewExpenseIntent.CategorySelected -> setState { copy(category = intent.category) }
            is NewExpenseIntent.RecurrenceSelected -> setState { copy(recurrence = intent.recurrence) }
            is NewExpenseIntent.TermSelected -> setState { copy(term = intent.term) }
            is NewExpenseIntent.AmountChanged -> {
                if (intent.value.isValidAmountInput()) setState { copy(amount = intent.value) }
            }
            is NewExpenseIntent.AmountTypeSelected -> setState { copy(amountType = intent.type) }
            is NewExpenseIntent.StartDateSelected -> setState {
                copy(startDate = intent.date, paymentDay = intent.date.dayOfMonth)
            }
            is NewExpenseIntent.EndDateSelected -> setState { copy(endDate = intent.date) }
            is NewExpenseIntent.PaymentDaySelected -> setState { copy(paymentDay = intent.day) }
            is NewExpenseIntent.OpenEndedChanged -> setState { copy(isOpenEnded = intent.value) }
            NewExpenseIntent.SaveClicked -> save()
        }
    }

    private fun save() {
        val state = currentState
        val amount = state.parsedAmount ?: return
        if (!state.canSave) return

        setState { copy(isSaving = true) }
        viewModelScope.launch {
            addExpense(state.toExpense(amount))
            sendEffect(NewExpenseEffect.NavigateBack)
        }
    }

    private fun NewExpenseState.toExpense(amount: Money) = Expense(
        id = 0,
        workspaceId = 0,
        title = title.trim(),
        icon = icon,
        category = category,
        amount = amount,
        schedule = when (recurrence) {
            Recurrence.ONE_TIME -> Schedule.OneTime(startDate)
            Recurrence.MONTHLY -> Schedule.Monthly(
                startDate = startDate,
                paymentDay = paymentDay,
                endDate = endDate.takeUnless { isOpenEnded }
            )
        },
        amountType = amountType,
        term = term.takeIf { recurrence == Recurrence.MONTHLY }
    )

    private companion object {
        const val MAX_TITLE_LENGTH = 40
    }
}