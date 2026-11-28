package com.example.banka.presentation.screen.savingdetail

import androidx.lifecycle.viewModelScope
import com.example.banka.core.mvi.MviViewModel
import com.example.banka.domain.usecase.AddSavingDepositUseCase
import com.example.banka.domain.usecase.CompleteSavingUseCase
import com.example.banka.domain.usecase.DeleteSavingUseCase
import com.example.banka.domain.usecase.ObserveSavingProgressUseCase
import com.example.banka.domain.usecase.PauseSavingUseCase
import com.example.banka.domain.usecase.ResumeSavingUseCase
import com.example.banka.domain.usecase.SetSavingMonthSkippedUseCase
import com.example.banka.presentation.ui.format.isValidAmountInput
import dagger.assisted.Assisted
import dagger.assisted.AssistedFactory
import dagger.assisted.AssistedInject
import dagger.hilt.android.lifecycle.HiltViewModel
import java.time.Clock
import java.time.LocalDate
import java.time.YearMonth
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.launch

@HiltViewModel(assistedFactory = SavingDetailViewModel.Factory::class)
class SavingDetailViewModel @AssistedInject constructor(
    @Assisted private val savingId: Long,
    observeSavingProgress: ObserveSavingProgressUseCase,
    private val addDeposit: AddSavingDepositUseCase,
    private val completeSaving: CompleteSavingUseCase,
    private val setMonthSkipped: SetSavingMonthSkippedUseCase,
    private val pauseSaving: PauseSavingUseCase,
    private val resumeSaving: ResumeSavingUseCase,
    private val deleteSaving: DeleteSavingUseCase,
    private val clock: Clock
) : MviViewModel<SavingDetailState, SavingDetailIntent, SavingDetailEffect>(
    initialState = SavingDetailState(currentMonth = YearMonth.now(clock))
) {
    private var isClosed = false

    init {
        observeSavingProgress(savingId, currentState.currentMonth)
            .onEach { progress ->
                if (progress == null) {
                    close()
                } else {
                    setState { copy(progress = progress) }
                }
            }
            .launchIn(viewModelScope)
    }

    override fun onIntent(intent: SavingDetailIntent) {
        when (intent) {
            SavingDetailIntent.EditClicked -> sendEffect(SavingDetailEffect.NavigateToEdit(savingId))
            SavingDetailIntent.DepositClicked -> setState { copy(sheet = SavingEntrySheet.Deposit()) }
            SavingDetailIntent.SkipClicked -> setState { copy(sheet = SavingEntrySheet.Skip()) }
            SavingDetailIntent.CancelSkipClicked -> launch {
                setMonthSkipped(savingId, currentState.currentMonth, skipped = false)
            }
            is SavingDetailIntent.SheetAmountChanged -> updateSheet { sheet ->
                if (sheet is SavingEntrySheet.Deposit && intent.value.isValidAmountInput()) {
                    sheet.copy(amount = intent.value)
                } else {
                    sheet
                }
            }
            is SavingDetailIntent.SheetNoteChanged -> updateSheet { sheet ->
                val note = intent.value.take(MAX_NOTE_LENGTH)
                when (sheet) {
                    is SavingEntrySheet.Deposit -> sheet.copy(note = note)
                    is SavingEntrySheet.Skip -> sheet.copy(note = note)
                }
            }
            SavingDetailIntent.SheetConfirmed -> confirmSheet()
            SavingDetailIntent.SheetDismissed -> setState { copy(sheet = null) }
            SavingDetailIntent.CompleteClicked -> setState { copy(dialog = SavingDetailDialog.COMPLETE) }
            SavingDetailIntent.PauseClicked -> setState { copy(dialog = SavingDetailDialog.PAUSE) }
            SavingDetailIntent.ResumeClicked -> launch { resumeSaving(savingId, currentState.currentMonth) }
            SavingDetailIntent.DeleteClicked -> setState { copy(dialog = SavingDetailDialog.DELETE) }
            SavingDetailIntent.DialogConfirmed -> confirmDialog()
            SavingDetailIntent.DialogDismissed -> setState { copy(dialog = null) }
        }
    }

    private fun updateSheet(reducer: (SavingEntrySheet) -> SavingEntrySheet) {
        setState { copy(sheet = sheet?.let(reducer)) }
    }

    private fun confirmSheet() {
        val state = currentState
        val sheet = state.sheet ?: return
        if (!state.canConfirmSheet) return

        setState { copy(sheet = null) }
        launch {
            when (sheet) {
                is SavingEntrySheet.Deposit -> {
                    val amount = sheet.parsedAmount ?: return@launch
                    addDeposit(savingId, amount, LocalDate.now(clock), sheet.note)
                }
                is SavingEntrySheet.Skip -> setMonthSkipped(savingId, state.currentMonth, skipped = true, note = sheet.note)
            }
        }
    }

    private fun confirmDialog() {
        val dialog = currentState.dialog ?: return
        setState { copy(dialog = null) }
        launch {
            when (dialog) {
                SavingDetailDialog.COMPLETE -> completeSaving(savingId, LocalDate.now(clock))
                SavingDetailDialog.PAUSE -> pauseSaving(savingId, currentState.currentMonth)
                SavingDetailDialog.DELETE -> deleteSaving(savingId)
            }
        }
    }

    private fun close() {
        if (isClosed) return
        isClosed = true
        sendEffect(SavingDetailEffect.NavigateBack)
    }

    private fun launch(block: suspend () -> Unit) {
        viewModelScope.launch { block() }
    }

    @AssistedFactory
    interface Factory {
        fun create(savingId: Long): SavingDetailViewModel
    }

    private companion object {
        const val MAX_NOTE_LENGTH = 60
    }
}