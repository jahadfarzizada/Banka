package com.example.banka.presentation.screen.home

import com.example.banka.core.mvi.MviViewModel
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject

@HiltViewModel
class HomeViewModel @Inject constructor() :
    MviViewModel<HomeState, HomeIntent, HomeEffect>(
        initialState = HomeState()
    ) {
    override fun onIntent(intent: HomeIntent) {
        when (intent) {
            HomeIntent.UnplannedExpenseClicked -> {
                setState { copy(isUnplannedExpenseOpen = true) }
            }

            HomeIntent.UnplannedExpenseDismissed -> {
                setState { copy(isUnplannedExpenseOpen = false) }
            }

            HomeIntent.NewExpenseClicked -> {
                sendEffect(HomeEffect.NavigateToNewExpense)
            }

            is HomeIntent.ExpenseClicked -> {
                sendEffect(HomeEffect.NavigateToExpenseDetail(intent.expenseId))
            }
        }
    }
}

