package com.example.banka.presentation.screen.expenses

import androidx.lifecycle.viewModelScope
import com.example.banka.core.mvi.MviViewModel
import com.example.banka.domain.usecase.ObserveMonthlyBudgetUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import java.time.Clock
import java.time.LocalDate
import java.time.YearMonth
import javax.inject.Inject
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach

@HiltViewModel
class ExpensesViewModel @Inject constructor(
    observeMonthlyBudget: ObserveMonthlyBudgetUseCase,
    clock: Clock
) : MviViewModel<ExpensesState, ExpensesIntent, ExpensesEffect>(
    initialState = ExpensesState(month = YearMonth.now(clock), today = LocalDate.now(clock))
) {
    private val month = MutableStateFlow(currentState.month)

    init {
        @OptIn(ExperimentalCoroutinesApi::class)
        month
            .flatMapLatest { observeMonthlyBudget(it) }
            .onEach { budget ->
                setState {
                    copy(
                        month = budget.month,
                        summary = budget.summary,
                        expenses = budget.expenses,
                        selectedCategory = selectedCategory?.takeIf { category ->
                            budget.expenses.any { it.expense.category == category }
                        },
                        isLoading = false
                    )
                }
            }
            .launchIn(viewModelScope)
    }

    override fun onIntent(intent: ExpensesIntent) {
        when (intent) {
            ExpensesIntent.PreviousMonthClicked -> changeMonth(-1)
            ExpensesIntent.NextMonthClicked -> changeMonth(1)
            is ExpensesIntent.CategorySelected -> setState { copy(selectedCategory = intent.category) }
            ExpensesIntent.AddExpenseClicked -> sendEffect(ExpensesEffect.NavigateToNewExpense)
            is ExpensesIntent.ExpenseClicked -> {
                sendEffect(ExpensesEffect.NavigateToExpenseDetail(intent.expenseId))
            }
            is ExpensesIntent.MonthSelected -> selectMonth(intent.month)
        }
    }

    private fun changeMonth(delta: Long) = selectMonth(month.value.plusMonths(delta))

    private fun selectMonth(target: YearMonth) {
        month.value = target
        setState { copy(month = target) }
    }
}