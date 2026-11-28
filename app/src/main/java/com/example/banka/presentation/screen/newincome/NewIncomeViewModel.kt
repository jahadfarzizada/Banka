package com.example.banka.presentation.screen.newincome

import androidx.lifecycle.viewModelScope
import com.example.banka.core.mvi.MviViewModel
import com.example.banka.domain.model.Income
import com.example.banka.domain.model.Money
import com.example.banka.domain.model.Schedule
import com.example.banka.domain.usecase.AddIncomeUseCase
import com.example.banka.domain.usecase.GetIncomeUseCase
import com.example.banka.domain.usecase.ObserveCurrentWorkspaceUseCase
import com.example.banka.domain.usecase.UpdateIncomeUseCase
import com.example.banka.presentation.ui.format.isValidAmountInput
import dagger.assisted.Assisted
import dagger.assisted.AssistedFactory
import dagger.assisted.AssistedInject
import dagger.hilt.android.lifecycle.HiltViewModel
import java.time.Clock
import java.time.YearMonth
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.launch

@HiltViewModel(assistedFactory = NewIncomeViewModel.Factory::class)
class NewIncomeViewModel @AssistedInject constructor(
    @Assisted incomeId: Long?,
    observeCurrentWorkspace: ObserveCurrentWorkspaceUseCase,
    private val getIncome: GetIncomeUseCase,
    private val addIncome: AddIncomeUseCase,
    private val updateIncome: UpdateIncomeUseCase,
    clock: Clock
) : MviViewModel<NewIncomeState, NewIncomeIntent, NewIncomeEffect>(
    initialState = NewIncomeState.initial(YearMonth.now(clock)).copy(
        isEditing = incomeId != null,
        isLoading = incomeId != null
    )
) {
    private var original: Income? = null

    init {
        observeCurrentWorkspace()
            .onEach { workspace -> setState { copy(workspaceName = workspace.name) } }
            .launchIn(viewModelScope)

        if (incomeId != null) load(incomeId)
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

    private fun load(incomeId: Long) {
        viewModelScope.launch {
            val income = getIncome(incomeId)
            if (income == null) {
                sendEffect(NewIncomeEffect.NavigateBack)
                return@launch
            }
            original = income
            setState { NewIncomeState.from(income).copy(workspaceName = workspaceName) }
        }
    }

    private fun save() {
        val state = currentState
        val amount = state.parsedAmount ?: return
        if (!state.canSave) return

        setState { copy(isSaving = true) }
        viewModelScope.launch {
            val income = state.toIncome(amount)
            val existing = original
            if (existing == null) {
                addIncome(income)
            } else {
                updateIncome(income.copy(id = existing.id, workspaceId = existing.workspaceId))
            }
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

    @AssistedFactory
    interface Factory {
        fun create(incomeId: Long?): NewIncomeViewModel
    }

    private companion object {
        const val MAX_TITLE_LENGTH = 40
    }
}
