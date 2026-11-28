package com.example.banka.presentation.screen.savings

import androidx.lifecycle.viewModelScope
import com.example.banka.core.mvi.MviViewModel
import com.example.banka.domain.usecase.ObserveSavingsOverviewUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import java.time.Clock
import java.time.YearMonth
import javax.inject.Inject
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach

@HiltViewModel
class SavingsViewModel @Inject constructor(
    observeSavingsOverview: ObserveSavingsOverviewUseCase,
    clock: Clock
) : MviViewModel<SavingsState, SavingsIntent, SavingsEffect>(
    initialState = SavingsState()
) {
    init {
        observeSavingsOverview(YearMonth.now(clock))
            .onEach { overview -> setState { copy(overview = overview, isLoading = false) } }
            .launchIn(viewModelScope)
    }

    override fun onIntent(intent: SavingsIntent) {
        when (intent) {
            SavingsIntent.NewSavingClicked -> sendEffect(SavingsEffect.NavigateToNewSaving)
            is SavingsIntent.FilterSelected -> setState { copy(filter = intent.filter) }
            is SavingsIntent.SavingClicked -> sendEffect(SavingsEffect.NavigateToSaving(intent.savingId))
        }
    }
}