package com.example.banka.presentation.screen.expenses

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.banka.R
import com.example.banka.core.ui.ObserveAsEvents
import com.example.banka.domain.model.AmountType
import com.example.banka.domain.model.BudgetSummary
import com.example.banka.domain.model.Expense
import com.example.banka.domain.model.ExpenseCategory
import com.example.banka.domain.model.ExpenseIcon
import com.example.banka.domain.model.ExpenseOccurrence
import com.example.banka.domain.model.ExpenseTerm
import com.example.banka.domain.model.Money
import com.example.banka.domain.model.Schedule
import com.example.banka.presentation.screen.expenses.component.ExpenseCard
import com.example.banka.presentation.screen.expenses.component.ExpensesHeader
import com.example.banka.presentation.screen.expenses.component.ExpensesSummaryCard
import com.example.banka.presentation.screen.expenses.component.FilterSection
import com.example.banka.presentation.screen.expenses.component.MonthSwitcher
import com.example.banka.presentation.screen.expenses.component.QuickAddCard
import com.example.banka.presentation.ui.component.BankaMonthPickerSheet
import com.example.banka.presentation.ui.theme.BankaTheme
import java.time.YearMonth

@Composable
fun ExpensesRoute(
    onNavigateToNewExpense: () -> Unit,
    onNavigateToExpenseDetail: (Long) -> Unit,
    viewModel: ExpensesViewModel = hiltViewModel()
) {
    val state by viewModel.state.collectAsStateWithLifecycle()

    ObserveAsEvents(viewModel.effect) { effect ->
        when (effect) {
            ExpensesEffect.NavigateToNewExpense -> onNavigateToNewExpense()
            is ExpensesEffect.NavigateToExpenseDetail -> onNavigateToExpenseDetail(effect.expenseId)
        }
    }

    ExpensesScreen(state = state, onIntent = viewModel::onIntent)
}

@Composable
fun ExpensesScreen(
    state: ExpensesState,
    onIntent: (ExpensesIntent) -> Unit,
    modifier: Modifier = Modifier
) {
    val horizontalPadding = Modifier.padding(horizontal = BankaTheme.spacing.screenMargin)

    var isMonthPickerOpen by rememberSaveable { mutableStateOf(false) }

    Scaffold(modifier = modifier.fillMaxSize()) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentPadding = PaddingValues(top = BankaTheme.spacing.sm, bottom = BankaTheme.spacing.xl),
            verticalArrangement = Arrangement.spacedBy(BankaTheme.spacing.md)
        ) {
            item(key = "header") { ExpensesHeader(modifier = horizontalPadding) }
            item(key = "month") {
                MonthSwitcher(
                    month = state.month,
                    onPrevious = { onIntent(ExpensesIntent.PreviousMonthClicked) },
                    onNext = { onIntent(ExpensesIntent.NextMonthClicked) },
                    onMonthClick = { isMonthPickerOpen = true },
                    modifier = horizontalPadding
                )
            }
            item(key = "summary") { ExpensesSummaryCard(state = state, modifier = horizontalPadding) }
            item(key = "quickAdd") {
                QuickAddCard(
                    onAddClick = { onIntent(ExpensesIntent.AddExpenseClicked) },
                    modifier = horizontalPadding
                )
            }
            if (state.categories.isNotEmpty()) {
                item(key = "filters") {
                    FilterSection(
                        categories = state.categories,
                        selected = state.selectedCategory,
                        onSelect = { onIntent(ExpensesIntent.CategorySelected(it)) }
                    )
                }
            }
            if (!state.isLoading && state.visibleExpenses.isEmpty()) {
                item(key = "empty") {
                    Text(
                        text = stringResource(R.string.expenses_empty),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.secondary,
                        textAlign = TextAlign.Center,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = BankaTheme.spacing.lg)
                    )
                }
            }
            items(items = state.visibleExpenses, key = { it.expense.id }) { occurrence ->
                ExpenseCard(
                    occurrence = occurrence,
                    isUpcoming = state.isUpcoming(occurrence),
                    onClick = { onIntent(ExpensesIntent.ExpenseClicked(occurrence.expense.id)) },
                    modifier = Modifier
                        .animateItem()
                        .then(horizontalPadding)
                )
            }
        }
    }
    if (isMonthPickerOpen) {
        BankaMonthPickerSheet(
            selected = state.month,
            current = YearMonth.from(state.today),
            onSelect = {
                onIntent(ExpensesIntent.MonthSelected(it))
                isMonthPickerOpen = false
            },
            onDismiss = { isMonthPickerOpen = false }
        )
    }
}

private val PreviewMonth = YearMonth.of(2026, 11)

private fun previewOccurrence(
    id: Long,
    title: String,
    icon: ExpenseIcon,
    category: ExpenseCategory,
    amount: Long,
    day: Int,
    monthly: Boolean
) = ExpenseOccurrence(
    expense = Expense(
        id = id,
        workspaceId = 1,
        title = title,
        icon = icon,
        category = category,
        amount = Money.ofMajor(amount),
        schedule = if (monthly) {
            Schedule.Monthly(PreviewMonth.atDay(day), day, endDate = null)
        } else {
            Schedule.OneTime(PreviewMonth.atDay(day))
        },
        amountType = AmountType.FIXED,
        term = if (monthly) ExpenseTerm.LONG else null
    ),
    date = PreviewMonth.atDay(day)
)

private val PreviewState = ExpensesState(
    month = PreviewMonth,
    today = PreviewMonth.atDay(16),
    summary = BudgetSummary(income = Money.ofMajor(900), expenses = Money.ofMajor(740)),
    expenses = listOf(
        previewOccurrence(1, "Qaz və elektrik", ExpenseIcon.FIRE, ExpenseCategory.UTILITIES, 150, 18, true),
        previewOccurrence(2, "İş lotereyası", ExpenseIcon.LOTTERY, ExpenseCategory.OTHER, 240, 15, false),
        previewOccurrence(3, "İpoteka krediti", ExpenseIcon.BANK, ExpenseCategory.CREDIT, 350, 5, true)
    ),
    isLoading = false
)

@Preview(name = "Xərclər", showBackground = true, heightDp = 1400)
@Composable
private fun ExpensesScreenPreview() {
    BankaTheme {
        ExpensesScreen(state = PreviewState, onIntent = {})
    }
}

@Preview(name = "Xərclər — filtr", showBackground = true, heightDp = 1100)
@Composable
private fun ExpensesScreenFilteredPreview() {
    BankaTheme {
        ExpensesScreen(state = PreviewState.copy(selectedCategory = ExpenseCategory.CREDIT), onIntent = {})
    }
}

@Preview(name = "Xərclər — boş ay", showBackground = true, heightDp = 900)
@Composable
private fun ExpensesScreenEmptyPreview() {
    BankaTheme {
        ExpensesScreen(
            state = ExpensesState(month = PreviewMonth, today = PreviewMonth.atDay(16), isLoading = false),
            onIntent = {}
        )
    }
}