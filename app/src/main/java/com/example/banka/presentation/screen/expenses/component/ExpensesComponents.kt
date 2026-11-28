package com.example.banka.presentation.screen.expenses.component

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import com.example.banka.R
import com.example.banka.domain.model.ExpenseCategory
import com.example.banka.presentation.mapper.iconRes
import com.example.banka.presentation.mapper.labelRes
import com.example.banka.presentation.screen.expenses.ExpensesState
import com.example.banka.presentation.ui.component.BankaCard
import com.example.banka.presentation.ui.component.BankaFilterChip
import com.example.banka.presentation.ui.component.BankaIconBadge
import com.example.banka.presentation.ui.component.BankaPrimaryButton
import com.example.banka.presentation.ui.format.format
import com.example.banka.presentation.ui.format.toMonthName
import com.example.banka.presentation.ui.format.toMonthYear
import com.example.banka.presentation.ui.format.uppercaseAz
import com.example.banka.presentation.ui.theme.BankaTheme
import java.time.YearMonth

private const val BADGE_ALPHA = 0.2f
private const val DIVIDER_ALPHA = 0.15f
private const val TRACK_ALPHA = 0.2f
private const val LEGEND_ALPHA = 0.8f
private const val PLANNED_DOT_ALPHA = 0.4f
private const val ACTIVE_FILTER_COUNT = 1

@Composable
fun ExpensesHeader(modifier: Modifier = Modifier) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(top = BankaTheme.spacing.sm),
        horizontalArrangement = Arrangement.spacedBy(BankaTheme.spacing.sm),
        verticalAlignment = Alignment.CenterVertically
    ) {
        BankaIconBadge(
            icon = painterResource(R.drawable.ic_account_balance),
            size = BankaTheme.sizes.iconBox,
            iconSize = BankaTheme.sizes.navIcon,
            containerColor = MaterialTheme.colorScheme.primaryContainer,
            contentColor = MaterialTheme.colorScheme.onPrimary
        )
        Text(text = stringResource(R.string.nav_expenses), style = MaterialTheme.typography.headlineMedium)
    }
}

@Composable
fun MonthSwitcher(
    month: YearMonth,
    onPrevious: () -> Unit,
    onNext: () -> Unit,
    onMonthClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = MaterialTheme.colorScheme

    BankaCard(
        modifier = modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.large,
        contentPadding = PaddingValues(horizontal = BankaTheme.spacing.sm, vertical = BankaTheme.spacing.xs)
    ) {
        Row(
            modifier = Modifier
                .clip(MaterialTheme.shapes.medium)
                .clickable(role = Role.Button, onClick = onMonthClick)
                .padding(horizontal = BankaTheme.spacing.sm, vertical = BankaTheme.spacing.xs),
            horizontalArrangement = Arrangement.spacedBy(BankaTheme.spacing.sm),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                painter = painterResource(R.drawable.ic_calendar_month),
                contentDescription = null,
                tint = colors.primaryContainer,
                modifier = Modifier.size(BankaTheme.sizes.navIcon)
            )
            AnimatedContent(
                targetState = month,
                transitionSpec = {
                    val direction = if (targetState > initialState) 1 else -1
                    (slideInHorizontally { it * direction } + fadeIn()) togetherWith
                            (slideOutHorizontally { -it * direction } + fadeOut())
                },
                label = "month"
            ) { target ->
                Text(text = target.toMonthYear(), style = MaterialTheme.typography.headlineMedium)
            }
            Icon(
                painter = painterResource(R.drawable.ic_expand_more),
                contentDescription = null,
                tint = colors.outline,
                modifier = Modifier.size(BankaTheme.sizes.iconSmall)
            )
        }
    }
}

@Composable
fun ExpensesSummaryCard(state: ExpensesState, modifier: Modifier = Modifier) {
    val colors = MaterialTheme.colorScheme
    val onCard = colors.onPrimary
    val accent = colors.primaryFixed

    BankaCard(
        modifier = modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.large,
        containerColor = colors.primaryContainer,
        verticalArrangement = Arrangement.spacedBy(BankaTheme.spacing.gutter)
    ) {
        Row(
            horizontalArrangement = Arrangement.spacedBy(BankaTheme.spacing.sm),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = stringResource(R.string.expenses_month_label, state.month.toMonthName()).uppercaseAz(),
                style = MaterialTheme.typography.labelSmall,
                color = accent
            )
            Row(
                modifier = Modifier
                    .clip(CircleShape)
                    .background(accent.copy(alpha = BADGE_ALPHA))
                    .padding(horizontal = BankaTheme.spacing.sm, vertical = BankaTheme.spacing.xxs),
                horizontalArrangement = Arrangement.spacedBy(BankaTheme.spacing.xs),
                verticalAlignment = Alignment.CenterVertically
            ) {
                LegendDot(color = accent)
                Text(
                    text = stringResource(R.string.expenses_operations, state.expenses.size),
                    style = MaterialTheme.typography.labelSmall,
                    color = accent
                )
            }
        }

        Text(
            text = state.summary.expenses.format(),
            style = BankaTheme.typography.amountDisplay,
            color = onCard
        )

        HorizontalDivider(thickness = Dp.Hairline, color = onCard.copy(alpha = DIVIDER_ALPHA))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = stringResource(R.string.expenses_budget, state.budget.format()),
                style = MaterialTheme.typography.labelMedium,
                color = colors.onPrimaryContainer
            )
            Text(
                text = stringResource(R.string.expenses_remaining, state.summary.balance.format(), state.usedPercent),
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.SemiBold,
                color = accent
            )
        }

        BudgetProgressBar(
            fraction = state.usedFraction,
            color = accent,
            trackColor = onCard.copy(alpha = TRACK_ALPHA)
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            LegendItem(
                text = stringResource(R.string.expenses_actual, state.actual.format()),
                dotColor = accent,
                textColor = onCard.copy(alpha = LEGEND_ALPHA)
            )
            LegendItem(
                text = stringResource(R.string.expenses_planned, state.planned.format()),
                dotColor = onCard.copy(alpha = PLANNED_DOT_ALPHA),
                textColor = onCard.copy(alpha = LEGEND_ALPHA)
            )
        }
    }
}

@Composable
private fun BudgetProgressBar(fraction: Float, color: Color, trackColor: Color) {
    val animatedFraction by animateFloatAsState(targetValue = fraction, label = "budgetProgress")

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(BankaTheme.sizes.progressHeight)
            .clip(CircleShape)
            .background(trackColor)
    ) {
        Box(
            modifier = Modifier
                .fillMaxHeight()
                .fillMaxWidth(animatedFraction)
                .clip(CircleShape)
                .background(color)
        )
    }
}

@Composable
private fun LegendItem(text: String, dotColor: Color, textColor: Color) {
    Row(
        horizontalArrangement = Arrangement.spacedBy(BankaTheme.spacing.xs),
        verticalAlignment = Alignment.CenterVertically
    ) {
        LegendDot(color = dotColor)
        Text(text = text, style = MaterialTheme.typography.bodySmall, color = textColor)
    }
}

@Composable
private fun LegendDot(color: Color) {
    Box(
        modifier = Modifier
            .size(BankaTheme.sizes.dot)
            .clip(CircleShape)
            .background(color)
    )
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun QuickAddCard(onAddClick: () -> Unit, modifier: Modifier = Modifier) {
    val colors = MaterialTheme.colorScheme

    BankaCard(
        modifier = modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.large,
        contentPadding = PaddingValues(BankaTheme.spacing.md),
        verticalArrangement = Arrangement.spacedBy(BankaTheme.spacing.gutter)
    ) {
        Row(horizontalArrangement = Arrangement.spacedBy(BankaTheme.spacing.gutter)) {
            BankaIconBadge(
                icon = painterResource(R.drawable.ic_event_note),
                containerColor = colors.primaryFixed,
                contentColor = colors.primary
            )
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(BankaTheme.spacing.xxs)
            ) {
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(BankaTheme.spacing.sm),
                    verticalArrangement = Arrangement.spacedBy(BankaTheme.spacing.xxs)
                ) {
                    Text(text = stringResource(R.string.expenses_quick_title), style = MaterialTheme.typography.labelLarge)
                    Text(
                        text = stringResource(R.string.expenses_quick_badge),
                        style = MaterialTheme.typography.labelSmall,
                        color = colors.onSurfaceVariant,
                        modifier = Modifier
                            .clip(CircleShape)
                            .background(colors.surfaceContainer)
                            .padding(horizontal = BankaTheme.spacing.sm, vertical = BankaTheme.spacing.xxs)
                    )
                }
                Text(
                    text = stringResource(R.string.expenses_quick_body),
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.onSurfaceVariant
                )
            }
        }
        BankaPrimaryButton(
            text = stringResource(R.string.home_add_expense),
            onClick = onAddClick,
            icon = painterResource(R.drawable.ic_add),
            modifier = Modifier.fillMaxWidth()
        )
    }
}

@Composable
fun FilterSection(
    categories: List<ExpenseCategory>,
    selected: ExpenseCategory?,
    onSelect: (ExpenseCategory?) -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = MaterialTheme.colorScheme

    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(BankaTheme.spacing.xs)) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = BankaTheme.spacing.screenMargin),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(BankaTheme.spacing.sm),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(text = stringResource(R.string.expenses_filters), style = MaterialTheme.typography.headlineMedium)
                if (selected != null) {
                    Box(
                        modifier = Modifier
                            .size(BankaTheme.sizes.navIcon)
                            .clip(CircleShape)
                            .background(colors.primaryContainer),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = ACTIVE_FILTER_COUNT.toString(),
                            style = MaterialTheme.typography.labelSmall,
                            color = colors.onPrimary
                        )
                    }
                }
            }
            if (selected != null) {
                TextButton(
                    onClick = { onSelect(null) },
                    colors = ButtonDefaults.textButtonColors(contentColor = colors.primaryContainer)
                ) {
                    Icon(
                        painter = painterResource(R.drawable.ic_restart_alt),
                        contentDescription = null,
                        modifier = Modifier.size(BankaTheme.sizes.iconXs)
                    )
                    Spacer(Modifier.width(BankaTheme.spacing.xs))
                    Text(text = stringResource(R.string.expenses_filter_reset), style = MaterialTheme.typography.labelMedium)
                }
            }
        }

        LazyRow(
            contentPadding = PaddingValues(
                horizontal = BankaTheme.spacing.screenMargin,
                vertical = BankaTheme.spacing.xs
            ),
            horizontalArrangement = Arrangement.spacedBy(BankaTheme.spacing.sm)
        ) {
            item(key = "all") {
                BankaFilterChip(
                    text = stringResource(R.string.expenses_filter_all),
                    icon = painterResource(R.drawable.ic_all_inclusive),
                    selected = selected == null,
                    onClick = { onSelect(null) }
                )
            }
            items(items = categories, key = { it.name }) { category ->
                BankaFilterChip(
                    text = stringResource(category.labelRes),
                    icon = painterResource(category.iconRes),
                    selected = selected == category,
                    onClick = { onSelect(category) }
                )
            }
        }
    }
}