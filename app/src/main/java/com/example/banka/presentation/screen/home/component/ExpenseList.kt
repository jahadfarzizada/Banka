package com.example.banka.presentation.screen.home.component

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
import com.example.banka.presentation.screen.home.HomeExpenseItem
import com.example.banka.presentation.ui.component.BankaButtonSize
import com.example.banka.presentation.ui.component.BankaCard
import com.example.banka.presentation.ui.component.BankaIconBadge
import com.example.banka.presentation.ui.component.BankaPrimaryButton
import com.example.banka.presentation.ui.component.BankaSecondaryButton
import com.example.banka.presentation.ui.component.BankaTag
import com.example.banka.presentation.ui.component.BankaTagStyle
import com.example.banka.presentation.ui.format.formatAsExpense
import com.example.banka.presentation.ui.format.toDayMonth
import com.example.banka.presentation.ui.theme.BankaTheme

@Composable
fun ExpensesSectionHeader(
    onUnplannedClick: () -> Unit,
    onAddClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = BankaTheme.spacing.xs),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = stringResource(R.string.home_expenses),
            style = MaterialTheme.typography.headlineMedium
        )
        Row(horizontalArrangement = Arrangement.spacedBy(BankaTheme.spacing.tagHorizontal)) {
            BankaSecondaryButton(
                text = stringResource(R.string.home_unplanned_short),
                onClick = onUnplannedClick,
                icon = painterResource(R.drawable.ic_bolt),
                size = BankaButtonSize.Small
            )
            BankaPrimaryButton(
                text = stringResource(R.string.home_add_expense),
                onClick = onAddClick,
                icon = painterResource(R.drawable.ic_add),
                size = BankaButtonSize.Small
            )
        }
    }
}

@Composable
fun ExpenseListCard(
    expenses: List<HomeExpenseItem>,
    onExpenseClick: (Long) -> Unit,
    modifier: Modifier = Modifier
) {
    BankaCard(
        modifier = modifier.fillMaxWidth(),
        contentPadding = PaddingValues(BankaTheme.spacing.sm)
    ) {
        if (expenses.isEmpty()) {
            Text(
                text = stringResource(R.string.home_empty_expenses),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.secondary,
                textAlign = TextAlign.Center,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = BankaTheme.spacing.lg)
            )
        } else {
            expenses.forEachIndexed { index, expense ->
                key(expense.id) {
                    if (index > 0) {
                        HorizontalDivider(
                            modifier = Modifier.padding(horizontal = BankaTheme.spacing.md),
                            thickness = Dp.Hairline,
                            color = MaterialTheme.colorScheme.surfaceContainerHigh
                        )
                    }
                    ExpenseRow(expense = expense, onClick = { onExpenseClick(expense.id) })
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun ExpenseRow(
    expense: HomeExpenseItem,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = MaterialTheme.colorScheme

    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(MaterialTheme.shapes.large)
            .clickable(onClick = onClick)
            .padding(BankaTheme.spacing.gutter),
        horizontalArrangement = Arrangement.spacedBy(BankaTheme.spacing.gutter),
        verticalAlignment = Alignment.CenterVertically
    ) {
        BankaIconBadge(icon = painterResource(expense.iconRes))

        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(BankaTheme.spacing.xs)
        ) {
            Text(
                text = expense.title.asString(),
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
                    text = expense.date.toDayMonth(),
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.secondary
                )
                BankaTag(
                    text = expense.category.label.asString(),
                    icon = painterResource(expense.category.iconRes),
                    style = BankaTagStyle.Category
                )
                expense.attributes.forEach { attribute ->
                    BankaTag(text = attribute.asString())
                }
            }
        }

        Text(
            text = expense.amount.formatAsExpense(),
            style = BankaTheme.typography.amountCard,
            maxLines = 1
        )
        Icon(
            painter = painterResource(R.drawable.ic_chevron_right),
            contentDescription = null,
            tint = colors.secondary,
            modifier = Modifier.size(BankaTheme.sizes.navIcon)
        )
    }
}