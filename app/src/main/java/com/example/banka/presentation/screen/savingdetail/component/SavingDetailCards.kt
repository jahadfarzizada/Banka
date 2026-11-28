package com.example.banka.presentation.screen.savingdetail.component

import androidx.annotation.DrawableRes
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import com.example.banka.R
import com.example.banka.domain.model.Money
import com.example.banka.domain.model.SavingMonth
import com.example.banka.domain.model.SavingMonthStatus
import com.example.banka.domain.model.SavingProgress
import com.example.banka.presentation.mapper.iconRes
import com.example.banka.presentation.ui.component.BankaCard
import com.example.banka.presentation.ui.component.BankaIconBadge
import com.example.banka.presentation.ui.component.BankaProgressBar
import com.example.banka.presentation.ui.format.format
import com.example.banka.presentation.ui.format.formatAsIncome
import com.example.banka.presentation.ui.format.formatPercent
import com.example.banka.presentation.ui.format.toMonthYear
import com.example.banka.presentation.ui.theme.BankaTheme

private const val BANNER_MUTED_ALPHA = 0.75f
private const val BANNER_ARROW_ALPHA = 0.15f

@Composable
fun SavingOverviewCard(progress: SavingProgress, modifier: Modifier = Modifier) {
    val goal = progress.goal
    val colors = MaterialTheme.colorScheme

    BankaCard(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(BankaTheme.spacing.md)
    ) {
        Row(
            horizontalArrangement = Arrangement.spacedBy(BankaTheme.spacing.gutter),
            verticalAlignment = Alignment.CenterVertically
        ) {
            BankaIconBadge(
                icon = painterResource(goal.icon.iconRes),
                size = BankaTheme.sizes.detailIcon,
                iconSize = BankaTheme.sizes.iconLarge,
                containerColor = colors.primaryContainer,
                contentColor = colors.onPrimary
            )
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(BankaTheme.spacing.xs)
            ) {
                Text(
                    text = goal.title,
                    style = MaterialTheme.typography.titleLarge,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                Row(
                    horizontalArrangement = Arrangement.spacedBy(BankaTheme.spacing.xs),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        painter = painterResource(R.drawable.ic_calendar_month),
                        contentDescription = null,
                        tint = colors.secondary,
                        modifier = Modifier.size(BankaTheme.sizes.iconXxs)
                    )
                    Text(
                        text = stringResource(R.string.savings_monthly_plan, goal.monthlyAmount.format()),
                        style = MaterialTheme.typography.bodySmall,
                        color = colors.secondary
                    )
                }
            }
            Column(
                horizontalAlignment = Alignment.End,
                verticalArrangement = Arrangement.spacedBy(BankaTheme.spacing.xs)
            ) {
                StatusTag(progress)
                progress.estimate?.let {
                    InfoChip(
                        iconRes = R.drawable.ic_schedule,
                        text = stringResource(R.string.saving_detail_months_left, it.months)
                    )
                }
            }
        }

        Column(verticalArrangement = Arrangement.spacedBy(BankaTheme.spacing.xxs)) {
            Text(
                text = stringResource(R.string.saving_detail_saved),
                style = MaterialTheme.typography.labelSmall,
                color = colors.secondary
            )
            Text(text = progress.saved.format(), style = BankaTheme.typography.amountDisplay)
        }

        Column(verticalArrangement = Arrangement.spacedBy(BankaTheme.spacing.sm)) {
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
                            .background(colors.primaryContainer)
                    )
                    Text(
                        text = stringResource(R.string.saving_detail_completed_percent, progress.fraction.formatPercent()),
                        style = MaterialTheme.typography.labelMedium,
                        color = colors.primaryContainer
                    )
                }
                Text(
                    text = stringResource(R.string.saving_detail_target, goal.target.format()),
                    style = MaterialTheme.typography.labelMedium,
                    color = colors.secondary
                )
            }
            BankaProgressBar(progress = progress.fraction)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    modifier = Modifier.weight(1f),
                    horizontalArrangement = Arrangement.spacedBy(BankaTheme.spacing.xs),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        painter = painterResource(R.drawable.ic_flag),
                        contentDescription = null,
                        tint = colors.secondary,
                        modifier = Modifier.size(BankaTheme.sizes.iconXs)
                    )
                    Text(
                        text = stringResource(
                            R.string.saving_detail_remaining,
                            progress.remaining.format(),
                            (1f - progress.fraction).formatPercent()
                        ),
                        style = MaterialTheme.typography.bodySmall,
                        color = colors.onSurfaceVariant
                    )
                }
                progress.estimate?.let {
                    InfoChip(text = stringResource(R.string.saving_detail_finish, it.finishMonth.toMonthYear()))
                }
            }
        }
    }
}

@Composable
private fun StatusTag(progress: SavingProgress) {
    val colors = MaterialTheme.colorScheme
    val (textRes, highlighted) = when {
        progress.isCompleted -> R.string.savings_status_completed to true
        progress.isPaused -> R.string.savings_status_paused to false
        else -> R.string.saving_status_active to true
    }

    Text(
        text = stringResource(textRes),
        style = MaterialTheme.typography.labelSmall,
        color = if (highlighted) colors.primaryContainer else colors.secondary,
        modifier = Modifier
            .clip(MaterialTheme.shapes.small)
            .background(if (highlighted) BankaTheme.colors.iconContainer else colors.surfaceContainerHigh)
            .padding(horizontal = BankaTheme.spacing.sm, vertical = BankaTheme.spacing.xxs)
    )
}

@Composable
private fun InfoChip(text: String, @DrawableRes iconRes: Int? = null) {
    Row(
        modifier = Modifier
            .clip(MaterialTheme.shapes.small)
            .background(MaterialTheme.colorScheme.surfaceContainerLow)
            .padding(horizontal = BankaTheme.spacing.sm, vertical = BankaTheme.spacing.xxs),
        horizontalArrangement = Arrangement.spacedBy(BankaTheme.spacing.xs),
        verticalAlignment = Alignment.CenterVertically
    ) {
        iconRes?.let {
            Icon(
                painter = painterResource(it),
                contentDescription = null,
                tint = MaterialTheme.colorScheme.secondary,
                modifier = Modifier.size(BankaTheme.sizes.iconXxs)
            )
        }
        Text(
            text = text,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.secondary
        )
    }
}

@Composable
fun CompleteSavingBanner(remaining: Money, onClick: () -> Unit, modifier: Modifier = Modifier) {
    val colors = MaterialTheme.colorScheme
    val onBanner = colors.onPrimary

    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(MaterialTheme.shapes.large)
            .background(Brush.linearGradient(listOf(colors.primaryContainer, colors.primary)))
            .clickable(role = Role.Button, onClick = onClick)
            .padding(BankaTheme.spacing.md),
        horizontalArrangement = Arrangement.spacedBy(BankaTheme.spacing.gutter),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(BankaTheme.spacing.xxs)
        ) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(BankaTheme.spacing.xs),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = stringResource(R.string.saving_complete_title),
                    style = MaterialTheme.typography.titleSmall,
                    color = onBanner
                )
                Icon(
                    painter = painterResource(R.drawable.ic_bolt),
                    contentDescription = null,
                    tint = colors.inversePrimary,
                    modifier = Modifier.size(BankaTheme.sizes.iconXs)
                )
            }
            Text(
                text = stringResource(R.string.saving_complete_subtitle, remaining.format()),
                style = MaterialTheme.typography.bodySmall,
                color = onBanner.copy(alpha = BANNER_MUTED_ALPHA),
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
        }
        Box(
            modifier = Modifier
                .size(BankaTheme.sizes.topBarAction)
                .clip(MaterialTheme.shapes.medium)
                .background(onBanner.copy(alpha = BANNER_ARROW_ALPHA)),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                painter = painterResource(R.drawable.ic_arrow_forward),
                contentDescription = null,
                tint = onBanner,
                modifier = Modifier.size(BankaTheme.sizes.navIcon)
            )
        }
    }
}

@Composable
fun SavingHistoryHeader(paidMonths: Int, skippedMonths: Int, modifier: Modifier = Modifier) {
    Column(
        modifier = modifier.padding(horizontal = BankaTheme.spacing.xs),
        verticalArrangement = Arrangement.spacedBy(BankaTheme.spacing.sm)
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(BankaTheme.spacing.xxs)) {
            Text(
                text = stringResource(R.string.saving_history_title),
                style = MaterialTheme.typography.headlineMedium
            )
            Text(
                text = stringResource(R.string.saving_history_subtitle),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.secondary
            )
        }
        Row(horizontalArrangement = Arrangement.spacedBy(BankaTheme.spacing.sm)) {
            CountChip(
                iconRes = R.drawable.ic_check,
                text = stringResource(R.string.saving_history_paid_count, paidMonths),
                containerColor = BankaTheme.colors.iconContainer,
                contentColor = MaterialTheme.colorScheme.primaryContainer
            )
            if (skippedMonths > 0) {
                CountChip(
                    iconRes = R.drawable.ic_pause,
                    text = stringResource(R.string.saving_history_skipped_count, skippedMonths),
                    containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                    contentColor = MaterialTheme.colorScheme.secondary
                )
            }
        }
    }
}

@Composable
private fun CountChip(@DrawableRes iconRes: Int, text: String, containerColor: Color, contentColor: Color) {
    Row(
        modifier = Modifier
            .clip(CircleShape)
            .background(containerColor)
            .padding(horizontal = BankaTheme.spacing.gutter, vertical = BankaTheme.spacing.xs),
        horizontalArrangement = Arrangement.spacedBy(BankaTheme.spacing.xs),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            painter = painterResource(iconRes),
            contentDescription = null,
            tint = contentColor,
            modifier = Modifier.size(BankaTheme.sizes.iconXxs)
        )
        Text(text = text, style = MaterialTheme.typography.labelSmall, color = contentColor)
    }
}

@Composable
fun SavingHistoryCard(months: List<SavingMonth>, modifier: Modifier = Modifier) {
    BankaCard(
        modifier = modifier.fillMaxWidth(),
        contentPadding = PaddingValues(vertical = BankaTheme.spacing.xs)
    ) {
        if (months.isEmpty()) {
            Text(
                text = stringResource(R.string.saving_history_empty),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.secondary,
                textAlign = TextAlign.Center,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(BankaTheme.spacing.lg)
            )
        }
        months.forEachIndexed { index, month ->
            if (index > 0) {
                HorizontalDivider(
                    color = BankaTheme.colors.border,
                    modifier = Modifier.padding(horizontal = BankaTheme.spacing.md)
                )
            }
            HistoryRow(month)
        }
    }
}

@Composable
private fun HistoryRow(month: SavingMonth) {
    val colors = MaterialTheme.colorScheme
    val isSkipped = month.status == SavingMonthStatus.SKIPPED
    val subtitle = when {
        isSkipped && month.note.isNotBlank() -> stringResource(R.string.saving_history_skipped_with_note, month.note)
        isSkipped -> stringResource(R.string.saving_history_skipped)
        month.planned == Money.Zero -> stringResource(R.string.saving_history_extra_only)
        month.extra > Money.Zero -> stringResource(R.string.saving_history_paid_with_extra, month.extra.format())
        else -> stringResource(R.string.saving_history_paid)
    }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = BankaTheme.spacing.md, vertical = BankaTheme.spacing.gutter),
        horizontalArrangement = Arrangement.spacedBy(BankaTheme.spacing.gutter),
        verticalAlignment = Alignment.CenterVertically
    ) {
        BankaIconBadge(
            icon = painterResource(if (isSkipped) R.drawable.ic_pause else R.drawable.ic_check),
            containerColor = if (isSkipped) colors.surfaceContainerHigh else BankaTheme.colors.iconContainer,
            contentColor = if (isSkipped) colors.secondary else colors.primaryContainer
        )
        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(BankaTheme.spacing.xxs)
        ) {
            Text(text = month.month.toMonthYear(), style = MaterialTheme.typography.titleSmall)
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = colors.secondary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
        Column(horizontalAlignment = Alignment.End) {
            Text(
                text = if (isSkipped) month.total.format() else month.total.formatAsIncome(),
                style = MaterialTheme.typography.titleSmall,
                color = if (isSkipped) colors.secondary else colors.primaryContainer
            )
            Text(
                text = stringResource(
                    if (isSkipped) R.string.saving_history_skipped else R.string.saving_history_status_success
                ),
                style = MaterialTheme.typography.labelSmall,
                color = colors.secondary
            )
        }
    }
}

@Composable
fun SavingSettingsCard(
    isCompleted: Boolean,
    isPaused: Boolean,
    canSkip: Boolean,
    isSkipped: Boolean,
    onEdit: () -> Unit,
    onSkip: () -> Unit,
    onCancelSkip: () -> Unit,
    onPause: () -> Unit,
    onResume: () -> Unit,
    onDelete: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(BankaTheme.spacing.sm)) {
        Text(
            text = stringResource(R.string.saving_settings_title),
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.secondary,
            modifier = Modifier.padding(horizontal = BankaTheme.spacing.xs)
        )
        BankaCard(
            modifier = Modifier.fillMaxWidth(),
            contentPadding = PaddingValues(vertical = BankaTheme.spacing.xs)
        ) {
            SettingsRow(R.drawable.ic_edit, R.string.saving_settings_edit, R.string.saving_settings_edit_hint, onEdit)
            when {
                isSkipped -> SettingsRow(
                    R.drawable.ic_play_arrow, R.string.saving_settings_unskip, R.string.saving_settings_unskip_hint, onCancelSkip
                )
                canSkip -> SettingsRow(
                    R.drawable.ic_pause, R.string.saving_settings_skip, R.string.saving_settings_skip_hint, onSkip
                )
            }
            if (!isCompleted) {
                if (isPaused) {
                    SettingsRow(
                        R.drawable.ic_play_arrow, R.string.saving_settings_resume, R.string.saving_settings_resume_hint, onResume
                    )
                } else {
                    SettingsRow(
                        R.drawable.ic_pause, R.string.saving_settings_pause, R.string.saving_settings_pause_hint, onPause
                    )
                }
            }
            SettingsRow(
                R.drawable.ic_delete, R.string.saving_settings_delete, R.string.saving_settings_delete_hint, onDelete,
                destructive = true
            )
        }
    }
}

@Composable
private fun SettingsRow(
    @DrawableRes iconRes: Int,
    titleRes: Int,
    hintRes: Int,
    onClick: () -> Unit,
    destructive: Boolean = false
) {
    val colors = MaterialTheme.colorScheme
    val accent = if (destructive) colors.error else colors.onSurface

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(role = Role.Button, onClick = onClick)
            .padding(horizontal = BankaTheme.spacing.md, vertical = BankaTheme.spacing.gutter),
        horizontalArrangement = Arrangement.spacedBy(BankaTheme.spacing.gutter),
        verticalAlignment = Alignment.CenterVertically
    ) {
        BankaIconBadge(
            icon = painterResource(iconRes),
            size = BankaTheme.sizes.topBarAction,
            iconSize = BankaTheme.sizes.navIcon,
            containerColor = if (destructive) colors.errorContainer else colors.surfaceContainerLow,
            contentColor = if (destructive) colors.error else colors.onSurfaceVariant
        )
        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(BankaTheme.spacing.xxs)
        ) {
            Text(text = stringResource(titleRes), style = MaterialTheme.typography.titleSmall, color = accent)
            Text(
                text = stringResource(hintRes),
                style = MaterialTheme.typography.bodySmall,
                color = colors.secondary
            )
        }
        Icon(
            painter = painterResource(R.drawable.ic_chevron_right),
            contentDescription = null,
            tint = if (destructive) colors.error else colors.outline,
            modifier = Modifier.size(BankaTheme.sizes.navIcon)
        )
    }
}