package com.example.banka.presentation.screen.home

import androidx.lifecycle.viewModelScope
import com.example.banka.core.mvi.MviViewModel
import com.example.banka.domain.usecase.AddUnplannedExpenseUseCase
import com.example.banka.domain.usecase.ObserveMonthlyBudgetUseCase
import com.example.banka.domain.usecase.ObserveWorkspacesUseCase
import com.example.banka.domain.usecase.SelectWorkspaceUseCase
import com.example.banka.presentation.mapper.toHomeItem
import com.example.banka.presentation.ui.format.isValidAmountInput
import dagger.hilt.android.lifecycle.HiltViewModel
import java.time.Clock
import java.time.YearMonth
import javax.inject.Inject
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.launch

@HiltViewModel
class HomeViewModel @Inject constructor(
    private val observeMonthlyBudget: ObserveMonthlyBudgetUseCase,
    private val addUnplannedExpense: AddUnplannedExpenseUseCase,
    private val observeWorkspaces: ObserveWorkspacesUseCase,
    private val selectWorkspace: SelectWorkspaceUseCase,
    clock: Clock
) : MviViewModel<HomeState, HomeIntent, HomeEffect>(
    initialState = HomeState(month = YearMonth.now(clock))
) {
    private val month = MutableStateFlow(currentState.month)

    init {
        observeBudget()
        observeWorkspaceList()
    }

    override fun onIntent(intent: HomeIntent) {
        when (intent) {
            HomeIntent.UnplannedExpenseClicked -> {
                setState { copy(unplannedForm = UnplannedExpenseForm()) }
            }

            HomeIntent.UnplannedExpenseDismissed -> {
                setState { copy(unplannedForm = null) }
            }

            is HomeIntent.UnplannedAmountChanged -> updateForm {
                if (intent.value.isValidAmountInput()) copy(amount = intent.value) else this
            }

            is HomeIntent.UnplannedNoteChanged -> updateForm {
                copy(note = intent.value.take(MAX_NOTE_LENGTH))
            }
            is HomeIntent.MonthSelected -> selectMonth(intent.month)

            HomeIntent.UnplannedExpenseSaved -> saveUnplannedExpense()

            HomeIntent.NewExpenseClicked -> sendEffect(HomeEffect.NavigateToNewExpense)

            is HomeIntent.ExpenseClicked -> {
                sendEffect(HomeEffect.NavigateToExpenseDetail(intent.expenseId))
            }
            is HomeIntent.WorkspaceSelected -> selectWorkspace(intent.workspaceId)
            HomeIntent.ManageWorkspacesClicked -> sendEffect(HomeEffect.NavigateToSettings)
            HomeIntent.IncomeClicked -> sendEffect(HomeEffect.NavigateToIncomes)
        }
    }

    @OptIn(ExperimentalCoroutinesApi::class)
    private fun observeBudget() {
        month
            .flatMapLatest { observeMonthlyBudget(it) }
            .onEach { budget ->
                setState {
                    copy(
                        workspaceId = budget.workspace.id,
                        workspaceName = budget.workspace.name,
                        month = budget.month,
                        summary = budget.summary,
                        expenses = budget.expenses.map { it.toHomeItem() }
                    )
                }
            }
            .launchIn(viewModelScope)
    }

    private fun updateForm(reducer: UnplannedExpenseForm.() -> UnplannedExpenseForm) {
        setState { copy(unplannedForm = unplannedForm?.reducer()) }
    }

    private fun saveUnplannedExpense() {
        val form = currentState.unplannedForm ?: return
        val amount = form.parsedAmount ?: return
        setState { copy(unplannedForm = null) }
        viewModelScope.launch { addUnplannedExpense(amount, form.note) }
    }

    private companion object {
        const val MAX_NOTE_LENGTH = 60
    }

    private fun selectMonth(target: YearMonth) {
        month.value = target
        setState { copy(month = target) }
    }

    private fun observeWorkspaceList() {
        observeWorkspaces()
            .onEach { workspaces -> setState { copy(workspaces = workspaces) } }
            .launchIn(viewModelScope)
    }
}

