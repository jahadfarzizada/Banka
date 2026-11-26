package com.example.banka.presentation.screen.home.component

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import com.example.banka.R
import com.example.banka.presentation.ui.component.BankaIconBadge
import com.example.banka.presentation.ui.format.toMonthYear
import com.example.banka.presentation.ui.theme.BankaShadows
import com.example.banka.presentation.ui.theme.BankaTheme
import com.example.banka.presentation.ui.theme.bankaShadow
import java.time.YearMonth

@Composable
fun HomeHeader(modifier: Modifier = Modifier) {
    Text(
        text = stringResource(R.string.app_name),
        style = MaterialTheme.typography.headlineMedium,
        fontWeight = FontWeight.Bold,
        color = MaterialTheme.colorScheme.primary,
        modifier = modifier.padding(top = BankaTheme.spacing.sm)
    )
}

@Composable
fun WorkspaceMonthBar(
    workspaceName: String,
    month: YearMonth,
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
            horizontalArrangement = Arrangement.spacedBy(BankaTheme.spacing.sm),
            verticalAlignment = Alignment.CenterVertically
        ) {
            BankaIconBadge(
                icon = painterResource(R.drawable.ic_domain),
                size = BankaTheme.sizes.workspaceIcon,
                iconSize = BankaTheme.sizes.iconXs,
                shape = MaterialTheme.shapes.small,
                containerColor = colors.surfaceContainerHighest,
                contentColor = colors.primary
            )
            Text(
                text = stringResource(R.string.home_workspace_label),
                style = MaterialTheme.typography.labelSmall,
                color = colors.secondary
            )
            Text(
                text = workspaceName,
                style = MaterialTheme.typography.labelMedium,
                color = colors.onSurface
            )
        }
        MonthChip(month = month)
    }
}

@Composable
private fun MonthChip(month: YearMonth, modifier: Modifier = Modifier) {
    val colors = MaterialTheme.colorScheme

    Row(
        modifier = modifier
            .bankaShadow(BankaShadows.card, CircleShape)
            .clip(CircleShape)
            .background(colors.surfaceContainerLowest)
            .padding(horizontal = BankaTheme.spacing.gutter, vertical = BankaTheme.spacing.xs),
        horizontalArrangement = Arrangement.spacedBy(BankaTheme.spacing.xs),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            painter = painterResource(R.drawable.ic_calendar_month),
            contentDescription = null,
            tint = colors.primary,
            modifier = Modifier.size(BankaTheme.sizes.iconXxs)
        )
        Text(
            text = month.toMonthYear(),
            style = MaterialTheme.typography.labelSmall,
            color = colors.onSurfaceVariant
        )
    }
}