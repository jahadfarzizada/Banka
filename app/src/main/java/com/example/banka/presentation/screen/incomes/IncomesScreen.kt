package com.example.banka.presentation.screen.incomes

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.banka.R
import com.example.banka.core.ui.ObserveAsEvents
import com.example.banka.core.ui.asString
import com.example.banka.domain.model.Income
import com.example.banka.domain.model.IncomeCategory
import com.example.banka.domain.model.Money
import com.example.banka.domain.model.Schedule
import com.example.banka.presentation.mapper.displayTitle
import com.example.banka.presentation.screen.incomes.component.IncomeListCard
import com.example.banka.presentation.screen.incomes.component.IncomeSummaryCard
import com.example.banka.presentation.ui.component.BankaButtonSize
import com.example.banka.presentation.ui.component.BankaConfirmDialog
import com.example.banka.presentation.ui.component.BankaPrimaryButton
import com.example.banka.presentation.ui.theme.BankaTheme
import java.time.YearMonth

@Composable
fun IncomesRoute(
    onNavigateToNewIncome: () -> Unit,
    onNavigateToEditIncome: (Long) -> Unit,
    viewModel: IncomesViewModel = hiltViewModel()
) {
    val state by viewModel.state.collectAsStateWithLifecycle()

    ObserveAsEvents(viewModel.effect) { effect ->
        when (effect) {
            IncomesEffect.NavigateToNewIncome -> onNavigateToNewIncome()
            is IncomesEffect.NavigateToEditIncome -> onNavigateToEditIncome(effect.incomeId)
        }
    }

    IncomesScreen(state = state, onIntent = viewModel::onIntent)
}

@Composable
fun IncomesScreen(
    state: IncomesState,
    onIntent: (IncomesIntent) -> Unit,
    modifier: Modifier = Modifier
) {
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
            item(key = "title") {
                Text(
                    text = stringResource(R.string.incomes_title),
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(top = BankaTheme.spacing.md)
                )
            }
            item(key = "summary") {
                IncomeSummaryCard(total = state.monthlyTotal, month = state.month)
            }
            item(key = "header") {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = BankaTheme.spacing.xs),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = stringResource(R.string.incomes_sources),
                        style = MaterialTheme.typography.headlineMedium
                    )
                    BankaPrimaryButton(
                        text = stringResource(R.string.incomes_add),
                        onClick = { onIntent(IncomesIntent.AddClicked) },
                        icon = painterResource(R.drawable.ic_add),
                        size = BankaButtonSize.Small
                    )
                }
            }
            if (!state.isLoading) {
                item(key = "list") {
                    IncomeListCard(
                        incomes = state.incomes,
                        month = state.month,
                        onIncomeClick = { onIntent(IncomesIntent.IncomeClicked(it)) },
                        onDeleteClick = { onIntent(IncomesIntent.DeleteClicked(it)) }
                    )
                }
            }
        }
    }

    state.pendingDelete?.let { income ->
        BankaConfirmDialog(
            title = stringResource(R.string.income_delete_title),
            message = stringResource(R.string.income_delete_message, income.displayTitle().asString()),
            confirmText = stringResource(R.string.common_delete),
            onConfirm = { onIntent(IncomesIntent.DeleteConfirmed) },
            onDismiss = { onIntent(IncomesIntent.DeleteDismissed) },
            destructive = true
        )
    }
}

private val PreviewMonth = YearMonth.of(2026, 11)

private val PreviewIncomes = listOf(
    Income(1, 1, "", IncomeCategory.MAIN_JOB, Money.ofMajor(1500),
        Schedule.Monthly(PreviewMonth.atDay(1), 1, endDate = null)),
    Income(2, 1, "Freelance layihə", IncomeCategory.SIDE_JOB, Money.ofMajor(300),
        Schedule.Monthly(PreviewMonth.atDay(10), 10, PreviewMonth.plusMonths(5).atDay(10))),
    Income(3, 1, "İllik bonus", IncomeCategory.OTHER, Money.ofMajor(200),
        Schedule.OneTime(PreviewMonth.plusMonths(1).atDay(5))),
    Income(4, 1, "Mağaza satışı", IncomeCategory.BUSINESS, Money.ofMajor(450),
        Schedule.OneTime(PreviewMonth.minusMonths(1).atDay(20)))
)

@Preview(name = "Gəlirlər", showBackground = true, heightDp = 900)
@Composable
private fun IncomesScreenPreview() {
    BankaTheme {
        IncomesScreen(
            state = IncomesState(month = PreviewMonth, incomes = PreviewIncomes, isLoading = false),
            onIntent = {}
        )
    }
}

@Preview(name = "Gəlirlər — boş", showBackground = true)
@Composable
private fun IncomesScreenEmptyPreview() {
    BankaTheme {
        IncomesScreen(
            state = IncomesState(month = PreviewMonth, isLoading = false),
            onIntent = {}
        )
    }
}
