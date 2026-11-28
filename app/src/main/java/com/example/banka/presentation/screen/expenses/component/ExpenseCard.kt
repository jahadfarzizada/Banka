package com.example.banka.presentation.screen.expenses.component

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import com.example.banka.R
import com.example.banka.core.ui.asString
import com.example.banka.domain.model.ExpenseOccurrence
import com.example.banka.presentation.mapper.attributes
import com.example.banka.presentation.mapper.displayTitle
import com.example.banka.presentation.mapper.drawableRes
import com.example.banka.presentation.mapper.iconRes
import com.example.banka.presentation.mapper.labelRes
import com.example.banka.presentation.ui.component.BankaCard
import com.example.banka.presentation.ui.component.BankaIconBadge
import com.example.banka.presentation.ui.component.BankaTag
import com.example.banka.presentation.ui.component.BankaTagStyle
import com.example.banka.presentation.ui.format.formatAsExpense
import com.example.banka.presentation.ui.format.toFullDate
import com.example.banka.presentation.ui.theme.BankaTheme

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ExpenseCard(
    occurrence: ExpenseOccurrence,
    isUpcoming: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val expense = occurrence.expense
    val colors = MaterialTheme.colorScheme

    BankaCard(
        modifier = modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.large,
        contentPadding = PaddingValues(BankaTheme.spacing.md),
        verticalArrangement = Arrangement.spacedBy(BankaTheme.spacing.gutter),
        onClick = onClick
    ) {
        Row(horizontalArrangement = Arrangement.spacedBy(BankaTheme.spacing.gutter)) {
            BankaIconBadge(
                icon = painterResource(expense.icon.drawableRes),
                containerColor = BankaTheme.colors.iconContainer
            )
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(BankaTheme.spacing.xxs)
            ) {
                Text(
                    text = expense.displayTitle().asString(),
                    style = MaterialTheme.typography.bodyLarge,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = occurrence.date.toFullDate(),
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.outline
                )
            }
            Column(
                horizontalAlignment = Alignment.End,
                verticalArrangement = Arrangement.spacedBy(BankaTheme.spacing.xs)
            ) {
                Text(
                    text = expense.amount.formatAsExpense(),
                    style = BankaTheme.typography.amountCard,
                    maxLines = 1
                )
                if (isUpcoming) UpcomingBadge()
            }
        }

        HorizontalDivider(thickness = Dp.Hairline, color = colors.surfaceContainer)

        Row(verticalAlignment = Alignment.CenterVertically) {
            FlowRow(
                modifier = Modifier.weight(1f),
                horizontalArrangement = Arrangement.spacedBy(BankaTheme.spacing.tagHorizontal),
                verticalArrangement = Arrangement.spacedBy(BankaTheme.spacing.xs)
            ) {
                BankaTag(
                    text = stringResource(expense.category.labelRes),
                    icon = painterResource(expense.category.iconRes),
                    style = BankaTagStyle.Category
                )
                expense.attributes().forEach { BankaTag(text = it.asString()) }
            }
            Icon(
                painter = painterResource(R.drawable.ic_chevron_right),
                contentDescription = null,
                tint = colors.outline,
                modifier = Modifier.size(BankaTheme.sizes.navIcon)
            )
        }
    }
}

@Composable
private fun UpcomingBadge() {
    Row(
        modifier = Modifier
            .clip(CircleShape)
            .background(BankaTheme.colors.iconContainer)
            .padding(horizontal = BankaTheme.spacing.sm, vertical = BankaTheme.spacing.xxs),
        horizontalArrangement = Arrangement.spacedBy(BankaTheme.spacing.xxs),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            painter = painterResource(R.drawable.ic_schedule),
            contentDescription = null,
            tint = MaterialTheme.colorScheme.primaryContainer,
            modifier = Modifier.size(BankaTheme.sizes.iconTag)
        )
        Text(
            text = stringResource(R.string.expenses_upcoming),
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.primaryContainer
        )
    }
}