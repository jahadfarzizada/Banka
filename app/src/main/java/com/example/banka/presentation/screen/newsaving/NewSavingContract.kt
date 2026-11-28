package com.example.banka.presentation.screen.newsaving

import com.example.banka.domain.model.Money
import com.example.banka.domain.model.SavingEstimate
import com.example.banka.domain.model.SavingGoal
import com.example.banka.domain.model.SavingIcon
import com.example.banka.presentation.ui.format.toInputText
import java.time.LocalDate
import java.time.YearMonth

data class NewSavingState(
    val title: String = "",
    val icon: SavingIcon = SavingIcon.CAR,
    val note: String = "",
    val target: String = "",
    val monthly: String = "",
    val startDate: LocalDate,
    val suggestedMonthly: Money? = null,
    val isEditing: Boolean = false,
    val isLoading: Boolean = false,
    val isSaving: Boolean = false
) {
    val parsedTarget: Money?
        get() = Money.parse(target)

    val parsedMonthly: Money?
        get() = Money.parse(monthly)

    val isMonthlyTooHigh: Boolean
        get() {
            val targetAmount = parsedTarget ?: return false
            val monthlyAmount = parsedMonthly ?: return false
            return monthlyAmount > targetAmount
        }

    val estimate: SavingEstimate?
        get() {
            val targetAmount = parsedTarget ?: return null
            val monthlyAmount = parsedMonthly ?: return null
            if (isMonthlyTooHigh) return null
            return SavingEstimate.of(targetAmount, monthlyAmount, YearMonth.from(startDate))
        }

    val canSave: Boolean
        get() = title.isNotBlank() && estimate != null && !isSaving && !isLoading

    companion object {
        fun from(goal: SavingGoal) = NewSavingState(
            title = goal.title,
            icon = goal.icon,
            note = goal.note,
            target = goal.target.toInputText(),
            monthly = goal.monthlyAmount.toInputText(),
            startDate = goal.startDate,
            isEditing = true
        )
    }
}

sealed interface NewSavingIntent {
    data class TitleChanged(val value: String) : NewSavingIntent
    data class IconSelected(val icon: SavingIcon) : NewSavingIntent
    data class NoteChanged(val value: String) : NewSavingIntent
    data class TargetChanged(val value: String) : NewSavingIntent
    data class TargetIncreased(val amount: Money) : NewSavingIntent
    data class MonthlyChanged(val value: String) : NewSavingIntent
    data class MonthlySliderMoved(val major: Float) : NewSavingIntent
    data class MonthlyStepped(val increase: Boolean) : NewSavingIntent
    data object SuggestionApplied : NewSavingIntent
    data class StartDateSelected(val date: LocalDate) : NewSavingIntent
    data object SaveClicked : NewSavingIntent
}

sealed interface NewSavingEffect {
    data object NavigateBack : NewSavingEffect
}