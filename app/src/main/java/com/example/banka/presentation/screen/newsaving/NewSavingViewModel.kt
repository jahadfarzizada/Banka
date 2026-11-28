package com.example.banka.presentation.screen.newsaving

import androidx.lifecycle.viewModelScope
import com.example.banka.core.mvi.MviViewModel
import com.example.banka.domain.budget.SavingPlanner
import com.example.banka.domain.model.Money
import com.example.banka.domain.model.SavingGoal
import com.example.banka.domain.usecase.AddSavingUseCase
import com.example.banka.domain.usecase.GetSavingUseCase
import com.example.banka.domain.usecase.ObserveMonthlyBudgetUseCase
import com.example.banka.domain.usecase.UpdateSavingUseCase
import com.example.banka.presentation.ui.format.isValidAmountInput
import com.example.banka.presentation.ui.format.toInputText
import dagger.assisted.Assisted
import dagger.assisted.AssistedFactory
import dagger.assisted.AssistedInject
import dagger.hilt.android.lifecycle.HiltViewModel
import java.time.Clock
import java.time.LocalDate
import java.time.YearMonth
import kotlin.math.roundToLong
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.launch

@HiltViewModel(assistedFactory = NewSavingViewModel.Factory::class)
class NewSavingViewModel @AssistedInject constructor(
    @Assisted savingId: Long?,
    observeMonthlyBudget: ObserveMonthlyBudgetUseCase,
    private val getSaving: GetSavingUseCase,
    private val addSaving: AddSavingUseCase,
    private val updateSaving: UpdateSavingUseCase,
    private val planner: SavingPlanner,
    clock: Clock
) : MviViewModel<NewSavingState, NewSavingIntent, NewSavingEffect>(
    initialState = NewSavingState(
        startDate = LocalDate.now(clock),
        isEditing = savingId != null,
        isLoading = savingId != null
    )
) {
    private var original: SavingGoal? = null

    init {
        if (savingId == null) {
            observeMonthlyBudget(YearMonth.now(clock))
                .onEach { budget ->
                    setState { copy(suggestedMonthly = planner.suggestMonthly(budget.summary.balance)) }
                }
                .launchIn(viewModelScope)
        } else {
            load(savingId)
        }
    }

    override fun onIntent(intent: NewSavingIntent) {
        when (intent) {
            is NewSavingIntent.TitleChanged -> setState { copy(title = intent.value.take(MAX_TITLE_LENGTH)) }
            is NewSavingIntent.IconSelected -> setState { copy(icon = intent.icon) }
            is NewSavingIntent.NoteChanged -> setState { copy(note = intent.value.take(MAX_NOTE_LENGTH)) }
            is NewSavingIntent.TargetChanged -> {
                if (intent.value.isValidAmountInput()) setState { copy(target = intent.value) }
            }
            is NewSavingIntent.TargetIncreased -> setState {
                copy(target = ((parsedTarget ?: Money.Zero) + intent.amount).toInputText())
            }
            is NewSavingIntent.MonthlyChanged -> {
                if (intent.value.isValidAmountInput()) setState { copy(monthly = intent.value) }
            }
            is NewSavingIntent.MonthlySliderMoved -> setMonthly(
                Money.ofMajor((intent.major / SLIDER_STEP).roundToLong() * SLIDER_STEP)
            )
            is NewSavingIntent.MonthlyStepped -> {
                val step = Money.ofMajor(if (intent.increase) MONTHLY_STEP else -MONTHLY_STEP)
                setMonthly((currentState.parsedMonthly ?: Money.Zero) + step)
            }
            NewSavingIntent.SuggestionApplied -> currentState.suggestedMonthly?.let(::setMonthly)
            is NewSavingIntent.StartDateSelected -> setState { copy(startDate = intent.date) }
            NewSavingIntent.SaveClicked -> save()
        }
    }

    private fun setMonthly(amount: Money) {
        setState {
            val upperBound = parsedTarget ?: amount
            val bounded = amount.coerceIn(Money.Zero, maxOf(upperBound, Money.Zero))
            copy(monthly = if (bounded > Money.Zero) bounded.toInputText() else "")
        }
    }

    private fun load(savingId: Long) {
        viewModelScope.launch {
            val goal = getSaving(savingId)
            if (goal == null) {
                sendEffect(NewSavingEffect.NavigateBack)
                return@launch
            }
            original = goal
            setState { NewSavingState.from(goal) }
        }
    }

    private fun save() {
        val state = currentState
        val target = state.parsedTarget ?: return
        val monthly = state.parsedMonthly ?: return
        if (!state.canSave) return

        setState { copy(isSaving = true) }
        viewModelScope.launch {
            val existing = original
            val goal = SavingGoal(
                id = existing?.id ?: 0,
                workspaceId = existing?.workspaceId ?: 0,
                title = state.title.trim(),
                icon = state.icon,
                note = state.note.trim(),
                target = target,
                monthlyAmount = monthly,
                startDate = state.startDate,
                pausedFrom = existing?.pausedFrom
            )
            if (existing == null) addSaving(goal) else updateSaving(goal)
            sendEffect(NewSavingEffect.NavigateBack)
        }
    }

    @AssistedFactory
    interface Factory {
        fun create(savingId: Long?): NewSavingViewModel
    }

    private companion object {
        const val MAX_TITLE_LENGTH = 40
        const val MAX_NOTE_LENGTH = 80
        const val SLIDER_STEP = 10L
        const val MONTHLY_STEP = 50L
    }
}