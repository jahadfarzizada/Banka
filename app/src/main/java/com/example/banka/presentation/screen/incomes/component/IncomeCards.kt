package com.example.banka.presentation.screen.incomes.component

import androidx.annotation.StringRes
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.key
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import com.example.banka.R
import com.example.banka.core.ui.asString
import com.example.banka.domain.model.Income
import com.example.banka.domain.model.Money
import com.example.banka.domain.model.Schedule
import com.example.banka.presentation.mapper.displayTitle
import com.example.banka.presentation.mapper.iconRes
import com.example.banka.presentation.mapper.labelRes
import com.example.banka.presentation.mapper.recurrenceLabelRes
import com.example.banka.presentation.ui.component.BankaCard
import com.example.banka.presentation.ui.component.BankaIconBadge
import com.example.banka.presentation.ui.component.BankaTag
import com.example.banka.presentation.ui.component.BankaTagStyle
import com.example.banka.presentation.ui.format.format
import com.example.banka.presentation.ui.format.formatAsIncome
import com.example.banka.presentation.ui.format.toFullDate
import com.example.banka.presentation.ui.format.toMonthYear
import com.example.banka.presentation.ui.theme.BankaTheme
import java.time.YearMonth

private const val ON_CARD_SECONDARY_ALPHA = 0.7f

@Composable
fun IncomeSummaryCard(total: Money, month: YearMonth, modifier: Modifier = Modifier) {
    val onCard = MaterialTheme.colorScheme.onPrimary

    BankaCard(
        modifier = modifier.fillMaxWidth(),
        containerColor = MaterialTheme.colorScheme.primaryContainer,
        verticalArrangement = Arrangement.spacedBy(BankaTheme.spacing.xs)
    ) {
        Text(
            text = stringResource(R.string.incomes_monthly_total, month.toMonthYear()),
            style = MaterialTheme.typography.labelMedium,
            color = onCard.copy(alpha = ON_CARD_SECONDARY_ALPHA)
        )
        Text(text = total.format(), style = BankaTheme.typography.amountDisplay, color = onCard)
    }
}

@Composable
fun IncomeListCard(
    incomes: List<Income>,
    month: YearMonth,
    onIncomeClick: (Long) -> Unit,
    onDeleteClick: (Income) -> Unit,
    modifier: Modifier = Modifier
) {
    BankaCard(
        modifier = modifier.fillMaxWidth(),
        contentPadding = PaddingValues(BankaTheme.spacing.sm)
    ) {
        if (incomes.isEmpty()) {
            Text(
                text = stringResource(R.string.incomes_empty),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.secondary,
                textAlign = TextAlign.Center,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = BankaTheme.spacing.lg)
            )
        } else {
            incomes.forEachIndexed { index, income ->
                key(income.id) {
                    if (index > 0) {
                        HorizontalDivider(
                            modifier = Modifier.padding(horizontal = BankaTheme.spacing.md),
                            thickness = Dp.Hairline,
                            color = MaterialTheme.colorScheme.surfaceContainerHigh
                        )
                    }
                    IncomeRow(
                        income = income,
                        month = month,
                        onClick = { onIncomeClick(income.id) },
                        onDeleteClick = { onDeleteClick(income) }
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun IncomeRow(
    income: Income,
    month: YearMonth,
    onClick: () -> Unit,
    onDeleteClick: () -> Unit
) {
    val colors = MaterialTheme.colorScheme

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(MaterialTheme.shapes.large)
            .clickable(onClick = onClick)
            .padding(start = BankaTheme.spacing.gutter, top = BankaTheme.spacing.gutter, bottom = BankaTheme.spacing.gutter),
        horizontalArrangement = Arrangement.spacedBy(BankaTheme.spacing.gutter),
        verticalAlignment = Alignment.CenterVertically
    ) {
        BankaIconBadge(icon = painterResource(income.category.iconRes))

        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(BankaTheme.spacing.xs)
        ) {
            Text(
                text = income.displayTitle().asString(),
                style = MaterialTheme.typography.bodyLarge,
                fontWeight = FontWeight.SemiBold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(BankaTheme.spacing.tagHorizontal),
                verticalArrangement = Arrangement.spacedBy(BankaTheme.spacing.xs)
            ) {
                Text(
                    text = income.periodText(),
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.secondary
                )
                BankaTag(
                    text = stringResource(income.category.labelRes),
                    icon = painterResource(income.category.iconRes),
                    style = BankaTagStyle.Category
                )
                BankaTag(text = stringResource(income.recurrenceLabelRes))
                income.statusRes(month)?.let { BankaTag(text = stringResource(it)) }
            }
        }

        Text(
            text = income.amount.formatAsIncome(),
            style = BankaTheme.typography.amountCard,
            color = colors.primaryContainer,
            maxLines = 1
        )
        IconButton(onClick = onDeleteClick) {
            Icon(
                painter = painterResource(R.drawable.ic_delete),
                contentDescription = stringResource(R.string.common_delete),
                tint = colors.secondary,
                modifier = Modifier.size(BankaTheme.sizes.navIcon)
            )
        }
    }
}

@Composable
private fun Income.periodText(): String = when (val schedule = schedule) {
    is Schedule.OneTime -> schedule.date.toFullDate()
    is Schedule.Monthly -> schedule.endDate
        ?.let { stringResource(R.string.incomes_period, schedule.startDate.toFullDate(), it.toFullDate()) }
        ?: stringResource(R.string.incomes_since, schedule.startDate.toFullDate())
}

@StringRes
private fun Income.statusRes(month: YearMonth): Int? = when {
    firstMonth > month -> R.string.incomes_upcoming
    !isActiveIn(month) -> R.string.incomes_finished
    else -> null
}
