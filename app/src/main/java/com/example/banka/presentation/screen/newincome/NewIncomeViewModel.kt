package com.example.banka.presentation.screen.newincome

import androidx.lifecycle.viewModelScope
import com.example.banka.core.mvi.MviViewModel
import com.example.banka.domain.model.Income
import com.example.banka.domain.model.Money
import com.example.banka.domain.model.Schedule
import com.example.banka.domain.usecase.AddIncomeUseCase
import com.example.banka.domain.usecase.ObserveCurrentWorkspaceUseCase
import com.example.banka.presentation.ui.format.isValidAmountInput
import dagger.hilt.android.lifecycle.HiltViewModel
import java.time.Clock
import java.time.YearMonth
import javax.inject.Inject
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.launch

@HiltViewModel
class NewIncomeViewModel @Inject constructor(
    observeCurrentWorkspace: ObserveCurrentWorkspaceUseCase,
    private val addIncome: AddIncomeUseCase,
    clock: Clock
) : MviViewModel<NewIncomeState, NewIncomeIntent, NewIncomeEffect>(
    initialState = NewIncomeState.initial(YearMonth.now(clock))
) {
    init {
        observeCurrentWorkspace()
            .onEach { workspace -> setState { copy(workspaceName = workspace.name) } }
            .launchIn(viewModelScope)
    }

    override fun onIntent(intent: NewIncomeIntent) {
        when (intent) {
            is NewIncomeIntent.TitleChanged -> setState { copy(title = intent.value.take(MAX_TITLE_LENGTH)) }
            is NewIncomeIntent.CategorySelected -> setState { copy(category = intent.category) }
            is NewIncomeIntent.RecurrenceSelected -> setState { copy(recurrence = intent.recurrence) }
            is NewIncomeIntent.AmountChanged -> {
                if (intent.value.isValidAmountInput()) setState { copy(amount = intent.value) }
            }
            is NewIncomeIntent.StartDateSelected -> setState { copy(startDate = intent.date) }
            is NewIncomeIntent.EndDateSelected -> setState { copy(endDate = intent.date) }
            NewIncomeIntent.SaveClicked -> save()
        }
    }

    private fun save() {
        val state = currentState
        val amount = state.parsedAmount ?: return
        if (!state.canSave) return

        setState { copy(isSaving = true) }
        viewModelScope.launch {
            addIncome(state.toIncome(amount))
            sendEffect(NewIncomeEffect.NavigateBack)
        }
    }

    private fun NewIncomeState.toIncome(amount: Money) = Income(
        id = 0,
        workspaceId = 0,
        title = title.trim(),
        category = category,
        amount = amount,
        schedule = when (recurrence) {
            IncomeRecurrence.ONE_TIME -> Schedule.OneTime(startDate)
            IncomeRecurrence.PERMANENT -> Schedule.Monthly(startDate, startDate.dayOfMonth, endDate = null)
            IncomeRecurrence.UNTIL_DATE -> Schedule.Monthly(startDate, startDate.dayOfMonth, endDate)
        }
    )

    private companion object {
        const val MAX_TITLE_LENGTH = 40
    }
}