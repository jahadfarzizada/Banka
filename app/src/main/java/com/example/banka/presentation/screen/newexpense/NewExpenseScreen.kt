package com.example.banka.presentation.screen.newexpense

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
import com.example.banka.presentation.screen.newexpense.component.AmountSection
import com.example.banka.presentation.screen.newexpense.component.CategorySection
import com.example.banka.presentation.screen.newexpense.component.DatesSection
import com.example.banka.presentation.screen.newexpense.component.IconPickerSheet
import com.example.banka.presentation.screen.newexpense.component.NameSection
import com.example.banka.presentation.screen.newexpense.component.ScheduleSection
import com.example.banka.presentation.screen.newexpense.component.SyncInfoCard
import com.example.banka.presentation.ui.component.BankaDatePickerDialog
import com.example.banka.presentation.ui.component.BankaPrimaryButton
import com.example.banka.presentation.ui.component.BankaTopBar
import com.example.banka.presentation.ui.component.WorkspaceBadge
import com.example.banka.presentation.ui.theme.BankaTheme
import java.time.LocalDate

private enum class DateTarget { START, END }

@Composable
fun NewExpenseRoute(
    onBack: () -> Unit,
    expenseId: Long? = null,
    viewModel: NewExpenseViewModel =
        hiltViewModel<NewExpenseViewModel, NewExpenseViewModel.Factory>(
            creationCallback = { factory -> factory.create(expenseId) }
        )
) {
    val state by viewModel.state.collectAsStateWithLifecycle()

    ObserveAsEvents(viewModel.effect) { effect ->
        when (effect) {
            NewExpenseEffect.NavigateBack -> onBack()
        }
    }

    NewExpenseScreen(state = state, onIntent = viewModel::onIntent, onBack = onBack)
}

@Composable
fun NewExpenseScreen(
    state: NewExpenseState,
    onIntent: (NewExpenseIntent) -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    var dateTarget by rememberSaveable { mutableStateOf<DateTarget?>(null) }
    var isIconPickerOpen by rememberSaveable { mutableStateOf(false) }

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
                    if (state.isEditing) R.string.edit_expense_title else R.string.new_expense_title
                ),
                onBack = onBack
            )

            WorkspaceBadge(name = state.workspaceName)

            NameSection(
                title = state.title,
                icon = state.icon,
                onTitleChange = { onIntent(NewExpenseIntent.TitleChanged(it)) },
                onIconClick = { isIconPickerOpen = true }
            )

            CategorySection(
                selected = state.category,
                options = state.categoryOptions,
                onSelect = { onIntent(NewExpenseIntent.CategorySelected(it)) }
            )

            ScheduleSection(
                recurrence = state.recurrence,
                term = state.term,
                onRecurrenceSelect = { onIntent(NewExpenseIntent.RecurrenceSelected(it)) },
                onTermSelect = { onIntent(NewExpenseIntent.TermSelected(it)) }
            )

            AmountSection(
                amount = state.amount,
                amountType = state.amountType,
                recurrence = state.recurrence,
                onAmountChange = { onIntent(NewExpenseIntent.AmountChanged(it)) },
                onAmountTypeSelect = { onIntent(NewExpenseIntent.AmountTypeSelected(it)) }
            )

            DatesSection(
                recurrence = state.recurrence,
                startDate = state.startDate,
                paymentDay = state.paymentDay,
                endDate = state.endDate,
                isOpenEnded = state.isOpenEnded,
                isEndDateValid = state.isEndDateValid,
                onStartDateClick = { dateTarget = DateTarget.START },
                onEndDateClick = { dateTarget = DateTarget.END },
                onPaymentDaySelect = { onIntent(NewExpenseIntent.PaymentDaySelected(it)) },
                onOpenEndedChange = { onIntent(NewExpenseIntent.OpenEndedChanged(it)) }
            )

            SyncInfoCard(workspaceName = state.workspaceName)

            Column(verticalArrangement = Arrangement.spacedBy(BankaTheme.spacing.sm)) {
                BankaPrimaryButton(
                    text = stringResource(R.string.common_save),
                    onClick = { onIntent(NewExpenseIntent.SaveClicked) },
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

    if (isIconPickerOpen) {
        IconPickerSheet(
            selected = state.icon,
            onSelect = {
                onIntent(NewExpenseIntent.IconSelected(it))
                isIconPickerOpen = false
            },
            onDismiss = { isIconPickerOpen = false }
        )
    }

    dateTarget?.let { target ->
        BankaDatePickerDialog(
            initialDate = if (target == DateTarget.START) state.startDate else state.endDate,
            onConfirm = { date ->
                onIntent(
                    if (target == DateTarget.START) NewExpenseIntent.StartDateSelected(date)
                    else NewExpenseIntent.EndDateSelected(date)
                )
                dateTarget = null
            },
            onDismiss = { dateTarget = null }
        )
    }
}

@Preview(name = "Yeni xərc — aylıq", showBackground = true, heightDp = 1300)
@Composable
private fun NewExpenseScreenMonthlyPreview() {
    BankaTheme {
        NewExpenseScreen(
            state = NewExpenseState.initial(LocalDate.of(2026, 11, 18)).copy(
                workspaceName = "Home",
                title = "Telefon krediti",
                amount = "75.00"
            ),
            onIntent = {},
            onBack = {}
        )
    }
}

@Preview(name = "Xərci redaktə et", showBackground = true, heightDp = 1300)
@Composable
private fun EditExpenseScreenPreview() {
    BankaTheme {
        NewExpenseScreen(
            state = NewExpenseState.initial(LocalDate.of(2026, 11, 1)).copy(
                workspaceName = "Home",
                title = "İpoteka",
                amount = "428.5",
                isOpenEnded = true,
                isEditing = true
            ),
            onIntent = {},
            onBack = {}
        )
    }
}

@Preview(name = "Yeni xərc — birdəfəlik", showBackground = true, heightDp = 1000)
@Composable
private fun NewExpenseScreenOneTimePreview() {
    BankaTheme {
        NewExpenseScreen(
            state = NewExpenseState.initial(LocalDate.of(2026, 11, 18)).copy(
                workspaceName = "Home",
                recurrence = Recurrence.ONE_TIME
            ),
            onIntent = {},
            onBack = {}
        )
    }
}
