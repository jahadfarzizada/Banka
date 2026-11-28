package com.example.banka.presentation.screen.savings

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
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
import com.example.banka.domain.budget.SavingPlanner
import com.example.banka.domain.model.Money
import com.example.banka.domain.model.Saving
import com.example.banka.domain.model.SavingGoal
import com.example.banka.domain.model.SavingIcon
import com.example.banka.domain.model.SavingsOverview
import com.example.banka.presentation.screen.savings.component.SavingGoalCard
import com.example.banka.presentation.screen.savings.component.SavingsEmptyCard
import com.example.banka.presentation.screen.savings.component.SavingsHeroCard
import com.example.banka.presentation.screen.savings.component.SavingsSectionHeader
import com.example.banka.presentation.ui.component.BankaIconBadge
import com.example.banka.presentation.ui.theme.BankaTheme
import java.time.YearMonth

@Composable
fun SavingsRoute(
    onNavigateToNewSaving: () -> Unit,
    onNavigateToSaving: (Long) -> Unit,
    viewModel: SavingsViewModel = hiltViewModel()
) {
    val state by viewModel.state.collectAsStateWithLifecycle()

    ObserveAsEvents(viewModel.effect) { effect ->
        when (effect) {
            SavingsEffect.NavigateToNewSaving -> onNavigateToNewSaving()
            is SavingsEffect.NavigateToSaving -> onNavigateToSaving(effect.savingId)
        }
    }

    SavingsScreen(state = state, onIntent = viewModel::onIntent)
}

@Composable
fun SavingsScreen(
    state: SavingsState,
    onIntent: (SavingsIntent) -> Unit,
    modifier: Modifier = Modifier
) {
    val goals = state.visibleGoals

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
                Row(
                    modifier = Modifier.padding(top = BankaTheme.spacing.md),
                    horizontalArrangement = Arrangement.spacedBy(BankaTheme.spacing.gutter),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    BankaIconBadge(
                        icon = painterResource(R.drawable.ic_savings),
                        containerColor = MaterialTheme.colorScheme.primaryContainer,
                        contentColor = MaterialTheme.colorScheme.onPrimary
                    )
                    Text(
                        text = stringResource(R.string.savings_title),
                        style = MaterialTheme.typography.headlineMedium,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
            item(key = "hero") {
                SavingsHeroCard(
                    overview = state.overview,
                    onNewSaving = { onIntent(SavingsIntent.NewSavingClicked) }
                )
            }
            item(key = "header") {
                SavingsSectionHeader(
                    count = goals.size,
                    filter = state.filter,
                    onFilterSelect = { onIntent(SavingsIntent.FilterSelected(it)) },
                    modifier = Modifier.padding(top = BankaTheme.spacing.sm)
                )
            }
            if (!state.isLoading && goals.isEmpty()) {
                item(key = "empty") {
                    SavingsEmptyCard(
                        messageRes = if (state.overview.goals.isEmpty()) R.string.savings_empty
                        else R.string.savings_empty_active
                    )
                }
            }
            items(items = goals, key = { it.goal.id }) { progress ->
                SavingGoalCard(
                    progress = progress,
                    onClick = { onIntent(SavingsIntent.SavingClicked(progress.goal.id)) },
                    modifier = Modifier.animateItem()
                )
            }
        }
    }
}

private val PreviewMonth = YearMonth.of(2026, 11)

private fun previewSaving(
    id: Long,
    title: String,
    icon: SavingIcon,
    note: String,
    target: Long,
    monthly: Long,
    monthsAgo: Long
) = Saving(
    goal = SavingGoal(
        id = id,
        workspaceId = 1,
        title = title,
        icon = icon,
        note = note,
        target = Money.ofMajor(target),
        monthlyAmount = Money.ofMajor(monthly),
        startDate = PreviewMonth.minusMonths(monthsAgo).atDay(1)
    ),
    entries = emptyList()
)

private val PreviewOverview = SavingPlanner().let { planner ->
    SavingsOverview(
        listOf(
            previewSaving(1, "Yeni avtomobil", SavingIcon.CAR, "", 12_000, 600, 13),
            previewSaving(2, "Təcili ehtiyat fondu", SavingIcon.SHIELD, "Təhlükəsizlik yastığı", 5_000, 425, 9),
            previewSaving(3, "Yay səyahəti", SavingIcon.FLIGHT, "İstirahət fondu", 8_000, 550, 3)
        ).map { planner.progress(it, PreviewMonth) }
    )
}

@Preview(name = "Yığım", showBackground = true, heightDp = 1100)
@Composable
private fun SavingsScreenPreview() {
    BankaTheme {
        SavingsScreen(
            state = SavingsState(overview = PreviewOverview, isLoading = false),
            onIntent = {}
        )
    }
}

@Preview(name = "Yığım — boş", showBackground = true)
@Composable
private fun SavingsScreenEmptyPreview() {
    BankaTheme {
        SavingsScreen(state = SavingsState(isLoading = false), onIntent = {})
    }
}