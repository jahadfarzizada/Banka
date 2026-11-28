package com.example.banka.presentation.screen.savings.component

import androidx.annotation.StringRes
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import com.example.banka.R
import com.example.banka.domain.model.SavingProgress
import com.example.banka.domain.model.SavingsOverview
import com.example.banka.presentation.mapper.iconRes
import com.example.banka.presentation.screen.savings.SavingsFilter
import com.example.banka.presentation.ui.component.BankaCard
import com.example.banka.presentation.ui.component.BankaIconBadge
import com.example.banka.presentation.ui.component.BankaProgressBar
import com.example.banka.presentation.ui.component.BankaSegmentedControl
import com.example.banka.presentation.ui.format.format
import com.example.banka.presentation.ui.format.formatAmount
import com.example.banka.presentation.ui.format.formatPercent
import com.example.banka.presentation.ui.theme.BankaShadows
import com.example.banka.presentation.ui.theme.BankaTheme
import com.example.banka.presentation.ui.theme.bankaShadow

private const val HERO_MUTED_ALPHA = 0.75f
private const val HERO_TRACK_ALPHA = 0.2f
private const val HERO_CHIP_ALPHA = 0.12f
private const val HIGH_PROGRESS = 0.5f

@Composable
fun SavingsHeroCard(
    overview: SavingsOverview,
    onNewSaving: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = MaterialTheme.colorScheme
    val onHero = colors.onPrimary
    val muted = onHero.copy(alpha = HERO_MUTED_ALPHA)
    val shape = MaterialTheme.shapes.extraLarge

    Column(
        modifier = modifier
            .fillMaxWidth()
            .bankaShadow(BankaShadows.floating, shape)
            .clip(shape)
            .background(Brush.linearGradient(listOf(colors.primaryContainer, colors.primary)))
            .padding(BankaTheme.spacing.lg),
        verticalArrangement = Arrangement.spacedBy(BankaTheme.spacing.md)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(BankaTheme.spacing.tagHorizontal),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(BankaTheme.sizes.dot)
                        .clip(CircleShape)
                        .background(colors.inversePrimary)
                )
                Text(
                    text = stringResource(R.string.savings_total_saved),
                    style = MaterialTheme.typography.labelSmall,
                    color = muted
                )
            }
            HeroChip(
                text = stringResource(R.string.savings_protected_fund),
                background = onHero.copy(alpha = HERO_CHIP_ALPHA)
            )
        }

        Text(
            text = overview.totalSaved.format(),
            style = BankaTheme.typography.amountDisplay,
            color = onHero
        )

        Column(verticalArrangement = Arrangement.spacedBy(BankaTheme.spacing.sm)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = stringResource(R.string.savings_total_target, overview.totalTarget.format()),
                    style = MaterialTheme.typography.bodySmall,
                    color = muted
                )
                Text(
                    text = stringResource(R.string.savings_completed_percent, overview.fraction.formatPercent()),
                    style = MaterialTheme.typography.labelMedium,
                    color = colors.inversePrimary
                )
            }
            BankaProgressBar(
                progress = overview.fraction,
                color = colors.inversePrimary,
                trackColor = onHero.copy(alpha = HERO_TRACK_ALPHA)
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = stringResource(R.string.savings_left_to_target),
                    style = MaterialTheme.typography.bodySmall,
                    color = muted
                )
                Text(
                    text = stringResource(
                        R.string.savings_amount_with_percent,
                        overview.totalRemaining.format(),
                        (1f - overview.fraction).formatPercent()
                    ),
                    style = MaterialTheme.typography.labelMedium,
                    color = onHero
                )
            }
        }

        Button(
            onClick = onNewSaving,
            modifier = Modifier
                .fillMaxWidth()
                .height(BankaTheme.sizes.buttonHeight),
            shape = MaterialTheme.shapes.medium,
            colors = ButtonDefaults.buttonColors(
                containerColor = colors.surfaceContainerLowest,
                contentColor = colors.primaryContainer
            )
        ) {
            Icon(
                painter = painterResource(R.drawable.ic_add_circle),
                contentDescription = null,
                modifier = Modifier.size(BankaTheme.sizes.navIcon)
            )
            Spacer(Modifier.width(BankaTheme.spacing.sm))
            Text(text = stringResource(R.string.savings_new), style = MaterialTheme.typography.labelLarge)
        }
    }
}

@Composable
private fun HeroChip(text: String, background: Color) {
    Row(
        modifier = Modifier
            .clip(CircleShape)
            .background(background)
            .padding(horizontal = BankaTheme.spacing.sm, vertical = BankaTheme.spacing.xxs),
        horizontalArrangement = Arrangement.spacedBy(BankaTheme.spacing.xs),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            painter = painterResource(R.drawable.ic_shield),
            contentDescription = null,
            tint = MaterialTheme.colorScheme.inversePrimary,
            modifier = Modifier.size(BankaTheme.sizes.iconXxs)
        )
        Text(
            text = text,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onPrimary
        )
    }
}

@Composable
fun SavingsSectionHeader(
    count: Int,
    filter: SavingsFilter,
    onFilterSelect: (SavingsFilter) -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(BankaTheme.spacing.sm),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = stringResource(R.string.savings_goals_title),
            style = MaterialTheme.typography.headlineMedium
        )
        Box(
            modifier = Modifier
                .size(BankaTheme.sizes.workspaceIcon)
                .clip(CircleShape)
                .background(MaterialTheme.colorScheme.surfaceContainerHigh),
            contentAlignment = Alignment.Center
        ) {
            Text(text = count.toString(), style = MaterialTheme.typography.labelSmall)
        }
        Spacer(Modifier.weight(1f))
        BankaSegmentedControl(
            options = SavingsFilter.entries,
            selected = filter,
            onSelect = onFilterSelect,
            label = { stringResource(it.labelRes) },
            compact = true
        )
    }
}

@Composable
fun SavingGoalCard(
    progress: SavingProgress,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val goal = progress.goal
    val colors = MaterialTheme.colorScheme

    BankaCard(
        modifier = modifier.fillMaxWidth(),
        onClick = onClick,
        verticalArrangement = Arrangement.spacedBy(BankaTheme.spacing.md)
    ) {
        Row(
            horizontalArrangement = Arrangement.spacedBy(BankaTheme.spacing.gutter),
            verticalAlignment = Alignment.CenterVertically
        ) {
            BankaIconBadge(icon = painterResource(goal.icon.iconRes))
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(BankaTheme.spacing.xxs)
            ) {
                Text(
                    text = goal.title,
                    style = MaterialTheme.typography.titleMedium,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = goal.note.ifBlank {
                        stringResource(R.string.savings_monthly_plan, goal.monthlyAmount.format())
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.secondary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            SavingStatusChip(progress)
            Icon(
                painter = painterResource(R.drawable.ic_chevron_right),
                contentDescription = null,
                tint = colors.outline,
                modifier = Modifier.size(BankaTheme.sizes.navIcon)
            )
        }

        Column(verticalArrangement = Arrangement.spacedBy(BankaTheme.spacing.sm)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Bottom
            ) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(BankaTheme.spacing.xs),
                    verticalAlignment = Alignment.Bottom
                ) {
                    Text(text = progress.saved.formatAmount(), style = BankaTheme.typography.amountCard)
                    Text(
                        text = stringResource(R.string.savings_of_target, goal.target.format()),
                        style = MaterialTheme.typography.bodySmall,
                        color = colors.secondary
                    )
                }
                Text(
                    text = stringResource(R.string.savings_remaining, progress.remaining.format()),
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.secondary
                )
            }
            BankaProgressBar(progress = progress.fraction)
        }
    }
}

@Composable
private fun SavingStatusChip(progress: SavingProgress) {
    val colors = MaterialTheme.colorScheme
    val highlighted = progress.isCompleted || (progress.isActive && progress.fraction >= HIGH_PROGRESS)
    val text = when {
        progress.isCompleted -> stringResource(R.string.savings_status_completed)
        progress.isPaused -> stringResource(R.string.savings_status_paused)
        else -> progress.fraction.formatPercent()
    }

    Box(
        modifier = Modifier
            .clip(CircleShape)
            .background(if (highlighted) BankaTheme.colors.iconContainer else colors.surfaceContainerHigh)
            .padding(horizontal = BankaTheme.spacing.sm, vertical = BankaTheme.spacing.xxs)
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelSmall,
            color = if (highlighted) colors.primaryContainer else colors.secondary
        )
    }
}

@Composable
fun SavingsEmptyCard(@StringRes messageRes: Int, modifier: Modifier = Modifier) {
    BankaCard(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(BankaTheme.spacing.sm)
    ) {
        BankaIconBadge(
            icon = painterResource(R.drawable.ic_savings),
            containerColor = BankaTheme.colors.iconContainer,
            modifier = Modifier.align(Alignment.CenterHorizontally)
        )
        Text(
            text = stringResource(messageRes),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.secondary,
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth()
        )
    }
}