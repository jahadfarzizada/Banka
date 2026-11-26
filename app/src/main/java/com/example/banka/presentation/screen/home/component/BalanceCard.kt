package com.example.banka.presentation.screen.home.component

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import com.example.banka.R
import com.example.banka.domain.model.BudgetSummary
import com.example.banka.domain.model.Money
import com.example.banka.presentation.ui.component.BankaCard
import com.example.banka.presentation.ui.component.BankaIconBadge
import com.example.banka.presentation.ui.format.format
import com.example.banka.presentation.ui.theme.BankaTheme

@Composable
fun BalanceCard(summary: BudgetSummary, modifier: Modifier = Modifier) {
    val colors = MaterialTheme.colorScheme

    BankaCard(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(BankaTheme.spacing.md)
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(BankaTheme.spacing.xs)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = stringResource(R.string.home_balance),
                    style = MaterialTheme.typography.labelMedium,
                    color = colors.secondary
                )
                BankaIconBadge(
                    icon = painterResource(R.drawable.ic_account_balance_wallet),
                    size = BankaTheme.sizes.badgeSmall,
                    iconSize = BankaTheme.sizes.iconSmall,
                    shape = CircleShape
                )
            }
            Text(
                text = summary.balance.format(),
                style = BankaTheme.typography.amountDisplay,
                color = if (summary.balance.isNegative) colors.error else colors.onSurface
            )
        }

        Row(horizontalArrangement = Arrangement.spacedBy(BankaTheme.spacing.gutter)) {
            BalancePill(
                label = stringResource(R.string.home_income),
                icon = painterResource(R.drawable.ic_arrow_downward_alt),
                iconTint = colors.primaryContainer,
                amount = summary.income,
                amountColor = colors.primaryContainer,
                modifier = Modifier.weight(1f)
            )
            BalancePill(
                label = stringResource(R.string.home_expenses),
                icon = painterResource(R.drawable.ic_arrow_upward_alt),
                iconTint = colors.secondary,
                amount = summary.expenses,
                amountColor = colors.onSurface,
                modifier = Modifier.weight(1f)
            )
        }

        CarryoverRow(carryover = summary.carryover)
    }
}

@Composable
private fun BalancePill(
    label: String,
    icon: Painter,
    iconTint: Color,
    amount: Money,
    amountColor: Color,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .clip(MaterialTheme.shapes.large)
            .background(MaterialTheme.colorScheme.surfaceContainerLow)
            .padding(BankaTheme.spacing.gutter),
        verticalArrangement = Arrangement.spacedBy(BankaTheme.spacing.xs)
    ) {
        Row(
            horizontalArrangement = Arrangement.spacedBy(BankaTheme.spacing.xs),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                painter = icon,
                contentDescription = null,
                tint = iconTint,
                modifier = Modifier.size(BankaTheme.sizes.iconXs)
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.secondary
            )
        }
        Text(text = amount.format(), style = BankaTheme.typography.amountCard, color = amountColor)
    }
}

@Composable
private fun CarryoverRow(carryover: Money, modifier: Modifier = Modifier) {
    val colors = MaterialTheme.colorScheme

    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(MaterialTheme.shapes.medium)
            .background(colors.surfaceContainerLow)
            .padding(horizontal = BankaTheme.spacing.gutter, vertical = BankaTheme.spacing.sm),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(
            horizontalArrangement = Arrangement.spacedBy(BankaTheme.spacing.tagHorizontal),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                painter = painterResource(R.drawable.ic_history_toggle_off),
                contentDescription = null,
                tint = colors.secondary,
                modifier = Modifier.size(BankaTheme.sizes.iconXs)
            )
            Text(
                text = stringResource(R.string.home_carryover),
                style = MaterialTheme.typography.bodySmall,
                color = colors.secondary
            )
        }
        Text(
            text = carryover.format(),
            style = MaterialTheme.typography.labelMedium,
            color = colors.onSurface
        )
    }
}