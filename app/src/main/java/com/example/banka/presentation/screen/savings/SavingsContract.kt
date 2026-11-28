package com.example.banka.presentation.screen.savings

import androidx.annotation.StringRes
import com.example.banka.R
import com.example.banka.domain.model.SavingProgress
import com.example.banka.domain.model.SavingsOverview

enum class SavingsFilter(@param:StringRes val labelRes: Int) {
    ACTIVE(R.string.savings_filter_active),
    ALL(R.string.savings_filter_all)
}

data class SavingsState(
    val overview: SavingsOverview = SavingsOverview(),
    val filter: SavingsFilter = SavingsFilter.ACTIVE,
    val isLoading: Boolean = true
) {
    val visibleGoals: List<SavingProgress>
        get() = when (filter) {
            SavingsFilter.ACTIVE -> overview.goals.filter { it.isActive }
            SavingsFilter.ALL -> overview.goals
        }
}

sealed interface SavingsIntent {
    data object NewSavingClicked : SavingsIntent
    data class FilterSelected(val filter: SavingsFilter) : SavingsIntent
    data class SavingClicked(val savingId: Long) : SavingsIntent
}

sealed interface SavingsEffect {
    data object NavigateToNewSaving : SavingsEffect
    data class NavigateToSaving(val savingId: Long) : SavingsEffect
}