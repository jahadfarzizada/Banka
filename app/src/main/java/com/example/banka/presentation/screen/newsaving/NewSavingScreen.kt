package com.example.banka.presentation.screen.newsaving

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.banka.R
import com.example.banka.core.ui.ObserveAsEvents
import com.example.banka.domain.model.Money
import com.example.banka.domain.model.SavingIcon
import com.example.banka.presentation.screen.newsaving.component.SavingAmountsSection
import com.example.banka.presentation.screen.newsaving.component.SavingEstimateCard
import com.example.banka.presentation.screen.newsaving.component.SavingIntroCard
import com.example.banka.presentation.screen.newsaving.component.SavingNameSection
import com.example.banka.presentation.ui.component.BankaDatePickerDialog
import com.example.banka.presentation.ui.component.BankaPrimaryButton
import com.example.banka.presentation.ui.component.BankaTopBar
import com.example.banka.presentation.ui.theme.BankaTheme
import java.time.LocalDate

@Composable
fun NewSavingRoute(
    onBack: () -> Unit,
    savingId: Long? = null,
    viewModel: NewSavingViewModel =
        hiltViewModel<NewSavingViewModel, NewSavingViewModel.Factory>(
            creationCallback = { factory -> factory.create(savingId) }
        )
) {
    val state by viewModel.state.collectAsStateWithLifecycle()

    ObserveAsEvents(viewModel.effect) { effect ->
        when (effect) {
            NewSavingEffect.NavigateBack -> onBack()
        }
    }

    NewSavingScreen(state = state, onIntent = viewModel::onIntent, onBack = onBack)
}

@Composable
fun NewSavingScreen(
    state: NewSavingState,
    onIntent: (NewSavingIntent) -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    var isDatePickerOpen by rememberSaveable { mutableStateOf(false) }

    Scaffold(modifier = modifier.fillMaxSize()) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .imePadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = BankaTheme.spacing.screenMargin)
                .padding(bottom = BankaTheme.spacing.xl),
            verticalArrangement = Arrangement.spacedBy(BankaTheme.spacing.md)
        ) {
            BankaTopBar(
                title = stringResource(
                    if (state.isEditing) R.string.edit_saving_title else R.string.new_saving_title
                ),
                onBack = onBack
            )

            if (!state.isEditing) SavingIntroCard()

            SavingNameSection(
                title = state.title,
                icon = state.icon,
                note = state.note,
                onTitleChange = { onIntent(NewSavingIntent.TitleChanged(it)) },
                onIconSelect = { onIntent(NewSavingIntent.IconSelected(it)) },
                onNoteChange = { onIntent(NewSavingIntent.NoteChanged(it)) }
            )

            SavingAmountsSection(
                target = state.target,
                targetMoney = state.parsedTarget,
                monthly = state.monthly,
                monthlyMoney = state.parsedMonthly,
                isMonthlyTooHigh = state.isMonthlyTooHigh,
                suggestedMonthly = state.suggestedMonthly,
                startDate = state.startDate,
                onTargetChange = { onIntent(NewSavingIntent.TargetChanged(it)) },
                onTargetIncrease = { onIntent(NewSavingIntent.TargetIncreased(it)) },
                onMonthlyChange = { onIntent(NewSavingIntent.MonthlyChanged(it)) },
                onSliderMove = { onIntent(NewSavingIntent.MonthlySliderMoved(it)) },
                onMonthlyStep = { onIntent(NewSavingIntent.MonthlyStepped(it)) },
                onSuggestionClick = { onIntent(NewSavingIntent.SuggestionApplied) },
                onStartDateClick = { isDatePickerOpen = true }
            )

            SavingEstimateCard(estimate = state.estimate, monthly = state.parsedMonthly)

            Column(verticalArrangement = Arrangement.spacedBy(BankaTheme.spacing.sm)) {
                BankaPrimaryButton(
                    text = stringResource(if (state.isEditing) R.string.common_save else R.string.new_saving_create),
                    onClick = { onIntent(NewSavingIntent.SaveClicked) },
                    icon = painterResource(R.drawable.ic_check),
                    enabled = state.canSave,
                    modifier = Modifier.fillMaxWidth()
                )
                TextButton(
                    onClick = onBack,
                    colors = ButtonDefaults.textButtonColors(contentColor = MaterialTheme.colorScheme.secondary),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(text = stringResource(R.string.common_cancel), style = MaterialTheme.typography.labelMedium)
                }
            }
        }
    }

    if (isDatePickerOpen) {
        BankaDatePickerDialog(
            initialDate = state.startDate,
            onConfirm = { date ->
                onIntent(NewSavingIntent.StartDateSelected(date))
                isDatePickerOpen = false
            },
            onDismiss = { isDatePickerOpen = false }
        )
    }
}

private val PreviewStart = LocalDate.of(2026, 11, 25)

@Preview(name = "Yeni yığım — doldurulmuş", showBackground = true, heightDp = 1300)
@Composable
private fun NewSavingFilledPreview() {
    BankaTheme {
        NewSavingScreen(
            state = NewSavingState(
                title = "Yeni avtomobil",
                icon = SavingIcon.CELEBRATION,
                target = "12000",
                monthly = "600",
                startDate = PreviewStart,
                suggestedMonthly = Money.ofMajor(110)
            ),
            onIntent = {},
            onBack = {}
        )
    }
}

@Preview(name = "Yeni yığım — boş", showBackground = true, heightDp = 1200)
@Composable
private fun NewSavingEmptyPreview() {
    BankaTheme {
        NewSavingScreen(
            state = NewSavingState(startDate = PreviewStart),
            onIntent = {},
            onBack = {}
        )
    }
}