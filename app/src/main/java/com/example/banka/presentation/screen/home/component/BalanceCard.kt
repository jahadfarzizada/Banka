package com.example.banka.presentation.screen.home.component

import androidx.annotation.DrawableRes
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.ui.tooling.preview.Preview
import com.example.banka.R
import com.example.banka.domain.model.BudgetSummary
import com.example.banka.domain.model.Money
import com.example.banka.presentation.ui.component.BankaCard
import com.example.banka.presentation.ui.component.BankaIconBadge
import com.example.banka.presentation.ui.format.format
import com.example.banka.presentation.ui.theme.BankaTheme

@Composable
fun BalanceCard(
    summary: BudgetSummary,
    onIncomeClick: () -> Unit,
    modifier: Modifier = Modifier
) {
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
                onClick = onIncomeClick,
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

        Column(verticalArrangement = Arrangement.spacedBy(BankaTheme.spacing.sm)) {
            if (summary.savings > Money.Zero) {
                SummaryRow(
                    iconRes = R.drawable.ic_savings,
                    label = stringResource(R.string.home_savings),
                    amount = summary.savings
                )
            }
            SummaryRow(
                iconRes = R.drawable.ic_history_toggle_off,
                label = stringResource(R.string.home_carryover),
                amount = summary.carryover
            )
        }
    }
}

@Composable
private fun BalancePill(
    label: String,
    icon: Painter,
    iconTint: Color,
    amount: Money,
    amountColor: Color,
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null
) {
    Column(
        modifier = modifier
            .clip(MaterialTheme.shapes.large)
            .then(if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier)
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
private fun SummaryRow(
    @DrawableRes iconRes: Int,
    label: String,
    amount: Money,
    modifier: Modifier = Modifier
) {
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
                painter = painterResource(iconRes),
                contentDescription = null,
                tint = colors.secondary,
                modifier = Modifier.size(BankaTheme.sizes.iconXs)
            )
            Text(
                text = label,
                style = MaterialTheme.typography.bodySmall,
                color = colors.secondary
            )
        }
        Text(
            text = amount.format(),
            style = MaterialTheme.typography.labelMedium,
            color = colors.onSurface
        )
    }
}

@Preview(name = "Balans — yığımla", showBackground = true, widthDp = 360)
@Composable
private fun BalanceCardWithSavingsPreview() {
    BankaTheme {
        BalanceCard(
            summary = BudgetSummary(
                income = Money.ofMajor(1800),
                expenses = Money.ofMajor(740),
                savings = Money.ofMajor(200)
            ),
            onIncomeClick = {}
        )
    }
}

@Preview(name = "Balans — mənfi, yığımsız", showBackground = true, widthDp = 360)
@Composable
private fun BalanceCardNegativePreview() {
    BankaTheme {
        BalanceCard(
            summary = BudgetSummary(
                income = Money.ofMajor(1800),
                expenses = Money.ofMajor(1750),
                carryover = Money.ofMajor(150)
            ),
            onIncomeClick = {}
        )
    }
}