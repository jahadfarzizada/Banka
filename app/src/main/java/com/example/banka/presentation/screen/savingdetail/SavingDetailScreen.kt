package com.example.banka.presentation.screen.savingdetail

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.banka.R
import com.example.banka.core.ui.ObserveAsEvents
import com.example.banka.domain.budget.SavingPlanner
import com.example.banka.domain.model.Money
import com.example.banka.domain.model.Saving
import com.example.banka.domain.model.SavingEntry
import com.example.banka.domain.model.SavingEntryType
import com.example.banka.domain.model.SavingGoal
import com.example.banka.domain.model.SavingIcon
import com.example.banka.presentation.screen.savingdetail.component.CompleteSavingBanner
import com.example.banka.presentation.screen.savingdetail.component.SavingEntryBottomSheet
import com.example.banka.presentation.screen.savingdetail.component.SavingHistoryCard
import com.example.banka.presentation.screen.savingdetail.component.SavingHistoryHeader
import com.example.banka.presentation.screen.savingdetail.component.SavingOverviewCard
import com.example.banka.presentation.screen.savingdetail.component.SavingSettingsCard
import com.example.banka.presentation.ui.component.BankaConfirmDialog
import com.example.banka.presentation.ui.component.BankaSecondaryButton
import com.example.banka.presentation.ui.component.BankaTopBar
import com.example.banka.presentation.ui.format.format
import com.example.banka.presentation.ui.theme.BankaTheme
import java.time.YearMonth

@Composable
fun SavingDetailRoute(
    savingId: Long,
    onBack: () -> Unit,
    onEdit: (Long) -> Unit,
    viewModel: SavingDetailViewModel =
        hiltViewModel<SavingDetailViewModel, SavingDetailViewModel.Factory>(
            creationCallback = { factory -> factory.create(savingId) }
        )
) {
    val state by viewModel.state.collectAsStateWithLifecycle()

    ObserveAsEvents(viewModel.effect) { effect ->
        when (effect) {
            SavingDetailEffect.NavigateBack -> onBack()
            is SavingDetailEffect.NavigateToEdit -> onEdit(effect.savingId)
        }
    }

    SavingDetailScreen(state = state, onIntent = viewModel::onIntent, onBack = onBack)
}

@Composable
fun SavingDetailScreen(
    state: SavingDetailState,
    onIntent: (SavingDetailIntent) -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val progress = state.progress

    Scaffold(modifier = modifier.fillMaxSize()) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentPadding = PaddingValues(
                start = BankaTheme.spacing.screenMargin,
                end = BankaTheme.spacing.screenMargin,
                bottom = BankaTheme.spacing.xl
            ),
            verticalArrangement = Arrangement.spacedBy(BankaTheme.spacing.md)
        ) {
            item(key = "top_bar") {
                BankaTopBar(title = stringResource(R.string.saving_detail_title), onBack = onBack)
            }
            if (progress == null) return@LazyColumn

            item(key = "overview") { SavingOverviewCard(progress = progress) }

            if (!progress.isCompleted) {
                if (progress.remaining > Money.Zero) {
                    item(key = "complete") {
                        CompleteSavingBanner(
                            remaining = progress.remaining,
                            onClick = { onIntent(SavingDetailIntent.CompleteClicked) }
                        )
                    }
                }
                item(key = "deposit") {
                    BankaSecondaryButton(
                        text = stringResource(R.string.saving_add_money),
                        onClick = { onIntent(SavingDetailIntent.DepositClicked) },
                        icon = painterResource(R.drawable.ic_add_circle),
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }

            item(key = "history_header") {
                SavingHistoryHeader(
                    paidMonths = state.paidMonths,
                    skippedMonths = state.skippedMonths,
                    modifier = Modifier.padding(top = BankaTheme.spacing.sm)
                )
            }
            item(key = "history") { SavingHistoryCard(months = progress.months) }

            item(key = "settings") {
                SavingSettingsCard(
                    isCompleted = progress.isCompleted,
                    isPaused = progress.isPaused,
                    canSkip = state.canSkipCurrentMonth,
                    isSkipped = state.isCurrentMonthSkipped,
                    onEdit = { onIntent(SavingDetailIntent.EditClicked) },
                    onSkip = { onIntent(SavingDetailIntent.SkipClicked) },
                    onCancelSkip = { onIntent(SavingDetailIntent.CancelSkipClicked) },
                    onPause = { onIntent(SavingDetailIntent.PauseClicked) },
                    onResume = { onIntent(SavingDetailIntent.ResumeClicked) },
                    onDelete = { onIntent(SavingDetailIntent.DeleteClicked) },
                    modifier = Modifier.padding(top = BankaTheme.spacing.sm)
                )
            }
        }
    }

    state.sheet?.let { sheet ->
        SavingEntryBottomSheet(
            sheet = sheet,
            canConfirm = state.canConfirmSheet,
            onAmountChange = { onIntent(SavingDetailIntent.SheetAmountChanged(it)) },
            onNoteChange = { onIntent(SavingDetailIntent.SheetNoteChanged(it)) },
            onConfirm = { onIntent(SavingDetailIntent.SheetConfirmed) },
            onDismiss = { onIntent(SavingDetailIntent.SheetDismissed) }
        )
    }

    if (progress != null) {
        state.dialog?.let { dialog ->
            SavingDialog(
                dialog = dialog,
                title = progress.goal.title,
                remaining = progress.remaining,
                onConfirm = { onIntent(SavingDetailIntent.DialogConfirmed) },
                onDismiss = { onIntent(SavingDetailIntent.DialogDismissed) }
            )
        }
    }
}

@Composable
private fun SavingDialog(
    dialog: SavingDetailDialog,
    title: String,
    remaining: Money,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit
) {
    when (dialog) {
        SavingDetailDialog.COMPLETE -> BankaConfirmDialog(
            title = stringResource(R.string.saving_dialog_complete_title),
            message = stringResource(R.string.saving_dialog_complete_message, remaining.format()),
            confirmText = stringResource(R.string.saving_dialog_complete_confirm),
            onConfirm = onConfirm,
            onDismiss = onDismiss
        )
        SavingDetailDialog.PAUSE -> BankaConfirmDialog(
            title = stringResource(R.string.saving_dialog_pause_title),
            message = stringResource(R.string.saving_dialog_pause_message),
            confirmText = stringResource(R.string.saving_dialog_pause_confirm),
            onConfirm = onConfirm,
            onDismiss = onDismiss
        )
        SavingDetailDialog.DELETE -> BankaConfirmDialog(
            title = stringResource(R.string.saving_dialog_delete_title),
            message = stringResource(R.string.saving_dialog_delete_message, title),
            confirmText = stringResource(R.string.common_delete),
            onConfirm = onConfirm,
            onDismiss = onDismiss,
            destructive = true
        )
    }
}

private val PreviewMonth = YearMonth.of(2026, 11)

private val PreviewSaving = Saving(
    goal = SavingGoal(
        id = 1,
        workspaceId = 1,
        title = "Yeni avtomobil",
        icon = SavingIcon.CAR,
        note = "",
        target = Money.ofMajor(12_000),
        monthlyAmount = Money.ofMajor(600),
        startDate = PreviewMonth.minusMonths(10).atDay(1)
    ),
    entries = listOf(
        SavingEntry(1, 1, SavingEntryType.SKIP, PreviewMonth.minusMonths(1).atDay(1), Money.Zero, ""),
        SavingEntry(2, 1, SavingEntryType.SKIP, PreviewMonth.minusMonths(8).atDay(1), Money.Zero, "Novruz bayramı"),
        SavingEntry(3, 1, SavingEntryType.DEPOSIT, PreviewMonth.minusMonths(4).atDay(12), Money.ofMajor(300), "Bonus")
    )
)

@Preview(name = "Yığım detalları", showBackground = true, heightDp = 1900)
@Composable
private fun SavingDetailPreview() {
    BankaTheme {
        SavingDetailScreen(
            state = SavingDetailState(
                currentMonth = PreviewMonth,
                progress = SavingPlanner().progress(PreviewSaving, PreviewMonth)
            ),
            onIntent = {},
            onBack = {}
        )
    }
}

@Preview(name = "Yığım detalları — yüklənir", showBackground = true)
@Composable
private fun SavingDetailLoadingPreview() {
    BankaTheme {
        Box {
            SavingDetailScreen(
                state = SavingDetailState(currentMonth = PreviewMonth),
                onIntent = {},
                onBack = {}
            )
        }
    }
}