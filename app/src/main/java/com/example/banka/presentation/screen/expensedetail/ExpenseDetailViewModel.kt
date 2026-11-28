package com.example.banka.presentation.screen.expensedetail

import androidx.lifecycle.viewModelScope
import com.example.banka.core.mvi.MviViewModel
import com.example.banka.domain.usecase.DeleteExpenseUseCase
import com.example.banka.domain.usecase.ObserveExpenseDetailUseCase
import dagger.assisted.Assisted
import dagger.assisted.AssistedFactory
import dagger.assisted.AssistedInject
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.launch

@HiltViewModel(assistedFactory = ExpenseDetailViewModel.Factory::class)
class ExpenseDetailViewModel @AssistedInject constructor(
    @Assisted private val expenseId: Long,
    observeExpenseDetail: ObserveExpenseDetailUseCase,
    private val deleteExpense: DeleteExpenseUseCase
) : MviViewModel<ExpenseDetailState, ExpenseDetailIntent, ExpenseDetailEffect>(
    initialState = ExpenseDetailState()
) {
    init {
        observeExpenseDetail(expenseId)
            .onEach { detail ->
                when {
                    detail != null -> setState { copy(detail = detail, isLoading = false) }
                    !currentState.isDeleting -> setState { copy(detail = null, isLoading = false) }
                }
            }
            .launchIn(viewModelScope)
    }

    override fun onIntent(intent: ExpenseDetailIntent) {
        when (intent) {
            ExpenseDetailIntent.EditClicked -> sendEffect(ExpenseDetailEffect.NavigateToEdit(expenseId))
            ExpenseDetailIntent.DeleteClicked -> setState { copy(isDeleteDialogOpen = true) }
            ExpenseDetailIntent.DeleteDismissed -> setState { copy(isDeleteDialogOpen = false) }
            ExpenseDetailIntent.DeleteConfirmed -> delete()
        }
    }

    private fun delete() {
        setState { copy(isDeleteDialogOpen = false, isDeleting = true) }
        viewModelScope.launch {
            deleteExpense(expenseId)
            sendEffect(ExpenseDetailEffect.NavigateBack)
        }
    }

    @AssistedFactory
    interface Factory {
        fun create(expenseId: Long): ExpenseDetailViewModel
    }
}
