package com.example.banka.presentation.screen.expensedetail

import android.content.Intent
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.banka.R
import com.example.banka.core.ui.ObserveAsEvents
import com.example.banka.core.ui.asString
import com.example.banka.domain.model.AmountType
import com.example.banka.domain.model.Expense
import com.example.banka.domain.model.ExpenseCategory
import com.example.banka.domain.model.ExpenseDetail
import com.example.banka.domain.model.ExpenseIcon
import com.example.banka.domain.model.Schedule
import com.example.banka.domain.model.ExpenseTerm
import com.example.banka.domain.model.Money
import com.example.banka.presentation.mapper.displayTitle
import com.example.banka.presentation.mapper.labelRes
import com.example.banka.presentation.screen.expensedetail.component.DeleteExpenseDialog
import com.example.banka.presentation.screen.expensedetail.component.ExpenseHeroCard
import com.example.banka.presentation.screen.expensedetail.component.ExpenseInfoCard
import com.example.banka.presentation.screen.expensedetail.component.ExpenseMoreMenu
import com.example.banka.presentation.ui.component.BankaPrimaryButton
import com.example.banka.presentation.ui.component.BankaTopBar
import com.example.banka.presentation.ui.format.format
import com.example.banka.presentation.ui.format.toFullDate
import com.example.banka.presentation.ui.theme.BankaTheme
import java.time.LocalDate

@Composable
fun ExpenseDetailRoute(
    expenseId: Long,
    onBack: () -> Unit,
    viewModel: ExpenseDetailViewModel =
        hiltViewModel<ExpenseDetailViewModel, ExpenseDetailViewModel.Factory>(
            creationCallback = { factory -> factory.create(expenseId) }
        )
) {
    val state by viewModel.state.collectAsStateWithLifecycle()

    ObserveAsEvents(viewModel.effect) { effect ->
        when (effect) {
            ExpenseDetailEffect.NavigateBack -> onBack()
        }
    }

    ExpenseDetailScreen(state = state, onIntent = viewModel::onIntent, onBack = onBack)
}

@Composable
fun ExpenseDetailScreen(
    state: ExpenseDetailState,
    onIntent: (ExpenseDetailIntent) -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val detail = state.detail

    Scaffold(modifier = modifier.fillMaxSize()) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = BankaTheme.spacing.screenMargin)
                .padding(bottom = BankaTheme.spacing.xl),
            verticalArrangement = Arrangement.spacedBy(BankaTheme.spacing.md)
        ) {
            BankaTopBar(
                title = stringResource(R.string.expense_detail_title),
                onBack = onBack,
                actions = {
                    if (detail != null) {
                        ExpenseMoreMenu(onDeleteClick = { onIntent(ExpenseDetailIntent.DeleteClicked) })
                    }
                }
            )

            when {
                state.isLoading -> Unit
                detail == null -> Text(
                    text = stringResource(R.string.expense_detail_not_found),
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.secondary,
                    textAlign = TextAlign.Center,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = BankaTheme.spacing.xl)
                )
                else -> {
                    ExpenseHeroCard(expense = detail.expense)
                    ExpenseInfoCard(detail = detail)
                    BankaPrimaryButton(
                        text = stringResource(R.string.expense_detail_share),
                        onClick = rememberShareReceipt(detail),
                        icon = painterResource(R.drawable.ic_receipt_long),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = BankaTheme.spacing.sm)
                    )
                }
            }
        }
    }

    if (state.isDeleteDialogOpen && detail != null) {
        DeleteExpenseDialog(
            expenseTitle = detail.expense.displayTitle().asString(),
            onConfirm = { onIntent(ExpenseDetailIntent.DeleteConfirmed) },
            onDismiss = { onIntent(ExpenseDetailIntent.DeleteDismissed) }
        )
    }
}

@Composable
private fun rememberShareReceipt(detail: ExpenseDetail): () -> Unit {
    val context = LocalContext.current
    val expense = detail.expense
    val receipt = stringResource(
        R.string.expense_detail_receipt,
        expense.displayTitle().asString(),
        expense.amount.format(),
        stringResource(expense.category.labelRes),
        expense.schedule.firstDate.toFullDate(),
        detail.workspaceName
    )

    return {
        val send = Intent(Intent.ACTION_SEND)
            .setType("text/plain")
            .putExtra(Intent.EXTRA_TEXT, receipt)
        context.startActivity(Intent.createChooser(send, null))
    }
}

private val PreviewMonthlyDetail = ExpenseDetail(
    expense = Expense(
        id = 1,
        workspaceId = 1,
        title = "Qaz və elektrik",
        icon = ExpenseIcon.FIRE,
        category = ExpenseCategory.UTILITIES,
        amount = Money.ofMajor(150),
        schedule = Schedule.Monthly(
            startDate = LocalDate.of(2026, 11, 18),
            paymentDay = 18,
            endDate = null
        ),
        amountType = AmountType.VARIABLE,
        term = ExpenseTerm.LONG
    ),
    workspaceName = "Home"
)

@Preview(name = "Xərc detalları — aylıq", showBackground = true, heightDp = 800)
@Composable
private fun ExpenseDetailMonthlyPreview() {
    BankaTheme {
        ExpenseDetailScreen(
            state = ExpenseDetailState(detail = PreviewMonthlyDetail, isLoading = false),
            onIntent = {},
            onBack = {}
        )
    }
}

@Preview(name = "Xərc detalları — birdəfəlik", showBackground = true, heightDp = 800)
@Composable
private fun ExpenseDetailOneTimePreview() {
    val oneTime = PreviewMonthlyDetail.copy(
        expense = PreviewMonthlyDetail.expense.copy(
            title = "",
            icon = ExpenseIcon.BOLT,
            category = ExpenseCategory.UNPLANNED,
            amount = Money(2550),
            schedule = Schedule.OneTime(LocalDate.of(2026, 11, 26)),
            term = null
        )
    )
    BankaTheme {
        ExpenseDetailScreen(
            state = ExpenseDetailState(detail = oneTime, isLoading = false),
            onIntent = {},
            onBack = {}
        )
    }
}

@Preview(name = "Xərc detalları — tapılmadı", showBackground = true)
@Composable
private fun ExpenseDetailNotFoundPreview() {
    BankaTheme {
        ExpenseDetailScreen(
            state = ExpenseDetailState(isLoading = false),
            onIntent = {},
            onBack = {}
        )
    }
}