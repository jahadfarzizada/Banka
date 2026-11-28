package com.example.banka.presentation.screen.newincome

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
import com.example.banka.domain.model.IncomeCategory
import com.example.banka.presentation.screen.newincome.component.IncomeAmountSection
import com.example.banka.presentation.screen.newincome.component.IncomeDatesSection
import com.example.banka.presentation.screen.newincome.component.IncomeNameSection
import com.example.banka.presentation.screen.newincome.component.IncomeSourceSection
import com.example.banka.presentation.screen.newincome.component.IncomeTypeSection
import com.example.banka.presentation.ui.component.BankaDatePickerDialog
import com.example.banka.presentation.ui.component.BankaPrimaryButton
import com.example.banka.presentation.ui.component.BankaTopBar
import com.example.banka.presentation.ui.component.WorkspaceBadge
import com.example.banka.presentation.ui.theme.BankaTheme
import java.time.YearMonth

private enum class IncomeDateTarget { START, END }

@Composable
fun NewIncomeRoute(
    onBack: () -> Unit,
    incomeId: Long? = null,
    viewModel: NewIncomeViewModel =
        hiltViewModel<NewIncomeViewModel, NewIncomeViewModel.Factory>(
            creationCallback = { factory -> factory.create(incomeId) }
        )
) {
    val state by viewModel.state.collectAsStateWithLifecycle()

    ObserveAsEvents(viewModel.effect) { effect ->
        when (effect) {
            NewIncomeEffect.NavigateBack -> onBack()
        }
    }

    NewIncomeScreen(state = state, onIntent = viewModel::onIntent, onBack = onBack)
}

@Composable
fun NewIncomeScreen(
    state: NewIncomeState,
    onIntent: (NewIncomeIntent) -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    var dateTarget by rememberSaveable { mutableStateOf<IncomeDateTarget?>(null) }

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
                    if (state.isEditing) R.string.edit_income_title else R.string.new_income_title
                ),
                onBack = onBack
            )

            WorkspaceBadge(name = state.workspaceName)

            IncomeNameSection(
                title = state.title,
                onTitleChange = { onIntent(NewIncomeIntent.TitleChanged(it)) }
            )

            IncomeSourceSection(
                selected = state.category,
                onSelect = { onIntent(NewIncomeIntent.CategorySelected(it)) }
            )

            IncomeTypeSection(
                recurrence = state.recurrence,
                onSelect = { onIntent(NewIncomeIntent.RecurrenceSelected(it)) }
            )

            IncomeAmountSection(
                amount = state.amount,
                recurrence = state.recurrence,
                onAmountChange = { onIntent(NewIncomeIntent.AmountChanged(it)) }
            )

            IncomeDatesSection(
                recurrence = state.recurrence,
                startDate = state.startDate,
                endDate = state.endDate,
                isEndDateValid = state.isEndDateValid,
                onStartDateClick = { dateTarget = IncomeDateTarget.START },
                onEndDateClick = { dateTarget = IncomeDateTarget.END }
            )

            Column(verticalArrangement = Arrangement.spacedBy(BankaTheme.spacing.sm)) {
                BankaPrimaryButton(
                    text = stringResource(R.string.common_save),
                    onClick = { onIntent(NewIncomeIntent.SaveClicked) },
                    icon = painterResource(R.drawable.ic_save),
                    enabled = state.canSave,
                    modifier = Modifier.fillMaxWidth()
                )
                TextButton(
                    onClick = onBack,
                    colors = ButtonDefaults.textButtonColors(contentColor = MaterialTheme.colorScheme.secondary),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(text = stringResource(R.string.new_expense_cancel), style = MaterialTheme.typography.labelMedium)
                }
            }
        }
    }

    dateTarget?.let { target ->
        BankaDatePickerDialog(
            initialDate = if (target == IncomeDateTarget.START) state.startDate else state.endDate,
            onConfirm = { date ->
                onIntent(
                    if (target == IncomeDateTarget.START) NewIncomeIntent.StartDateSelected(date)
                    else NewIncomeIntent.EndDateSelected(date)
                )
                dateTarget = null
            },
            onDismiss = { dateTarget = null }
        )
    }
}

@Preview(name = "Yeni gəlir — müddətli", showBackground = true, heightDp = 1000)
@Composable
private fun NewIncomeUntilDatePreview() {
    BankaTheme {
        NewIncomeScreen(
            state = NewIncomeState.initial(YearMonth.of(2026, 11)).copy(
                workspaceName = "Home",
                title = "Bravo maaşı",
                recurrence = IncomeRecurrence.UNTIL_DATE,
                amount = "1800"
            ),
            onIntent = {},
            onBack = {}
        )
    }
}

@Preview(name = "Yeni gəlir — birdəfəlik", showBackground = true, heightDp = 900)
@Composable
private fun NewIncomeOneTimePreview() {
    BankaTheme {
        NewIncomeScreen(
            state = NewIncomeState.initial(YearMonth.of(2026, 11)).copy(
                workspaceName = "Home",
                category = IncomeCategory.BUSINESS,
                recurrence = IncomeRecurrence.ONE_TIME
            ),
            onIntent = {},
            onBack = {}
        )
    }
}
