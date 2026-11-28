package com.example.banka.presentation.screen.savingdetail

import com.example.banka.domain.model.Money
import com.example.banka.domain.model.SavingMonthStatus
import com.example.banka.domain.model.SavingProgress
import java.time.YearMonth

sealed interface SavingEntrySheet {
    val note: String

    data class Deposit(
        val amount: String = "",
        override val note: String = ""
    ) : SavingEntrySheet {
        val parsedAmount: Money?
            get() = Money.parse(amount)
    }

    data class Skip(override val note: String = "") : SavingEntrySheet
}

enum class SavingDetailDialog { COMPLETE, PAUSE, DELETE }

data class SavingDetailState(
    val currentMonth: YearMonth,
    val progress: SavingProgress? = null,
    val sheet: SavingEntrySheet? = null,
    val dialog: SavingDetailDialog? = null
) {
    val paidMonths: Int
        get() = progress?.months?.count { it.status == SavingMonthStatus.PAID } ?: 0

    val skippedMonths: Int
        get() = progress?.months?.count { it.status == SavingMonthStatus.SKIPPED } ?: 0

    val isCurrentMonthSkipped: Boolean
        get() = progress?.months?.any {
            it.month == currentMonth && it.status == SavingMonthStatus.SKIPPED
        } == true

    val canSkipCurrentMonth: Boolean
        get() {
            val current = progress ?: return false
            return current.isActive && !isCurrentMonthSkipped && currentMonth >= current.goal.startMonth
        }

    val canConfirmSheet: Boolean
        get() = when (val current = sheet) {
            is SavingEntrySheet.Deposit -> current.parsedAmount != null
            is SavingEntrySheet.Skip -> true
            null -> false
        }
}

sealed interface SavingDetailIntent {
    data object EditClicked : SavingDetailIntent
    data object DepositClicked : SavingDetailIntent
    data object SkipClicked : SavingDetailIntent
    data object CancelSkipClicked : SavingDetailIntent
    data class SheetAmountChanged(val value: String) : SavingDetailIntent
    data class SheetNoteChanged(val value: String) : SavingDetailIntent
    data object SheetConfirmed : SavingDetailIntent
    data object SheetDismissed : SavingDetailIntent
    data object CompleteClicked : SavingDetailIntent
    data object PauseClicked : SavingDetailIntent
    data object ResumeClicked : SavingDetailIntent
    data object DeleteClicked : SavingDetailIntent
    data object DialogConfirmed : SavingDetailIntent
    data object DialogDismissed : SavingDetailIntent
}

sealed interface SavingDetailEffect {
    data object NavigateBack : SavingDetailEffect
    data class NavigateToEdit(val savingId: Long) : SavingDetailEffect
}