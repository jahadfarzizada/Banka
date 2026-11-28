package com.example.banka.presentation.screen.incomes

import androidx.lifecycle.viewModelScope
import com.example.banka.core.mvi.MviViewModel
import com.example.banka.domain.usecase.DeleteIncomeUseCase
import com.example.banka.domain.usecase.ObserveIncomesUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import java.time.Clock
import java.time.YearMonth
import javax.inject.Inject
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.launch

@HiltViewModel
class IncomesViewModel @Inject constructor(
    observeIncomes: ObserveIncomesUseCase,
    private val deleteIncome: DeleteIncomeUseCase,
    clock: Clock
) : MviViewModel<IncomesState, IncomesIntent, IncomesEffect>(
    initialState = IncomesState(month = YearMonth.now(clock))
) {
    init {
        observeIncomes()
            .onEach { incomes -> setState { copy(incomes = incomes, isLoading = false) } }
            .launchIn(viewModelScope)
    }

    override fun onIntent(intent: IncomesIntent) {
        when (intent) {
            IncomesIntent.AddClicked -> sendEffect(IncomesEffect.NavigateToNewIncome)
            is IncomesIntent.IncomeClicked -> sendEffect(IncomesEffect.NavigateToEditIncome(intent.incomeId))
            is IncomesIntent.DeleteClicked -> setState { copy(pendingDelete = intent.income) }
            IncomesIntent.DeleteDismissed -> setState { copy(pendingDelete = null) }
            IncomesIntent.DeleteConfirmed -> delete()
        }
    }

    private fun delete() {
        val income = currentState.pendingDelete ?: return
        setState { copy(pendingDelete = null) }
        viewModelScope.launch { deleteIncome(income.id) }
    }
}
