package com.example.banka.presentation.screen.newsaving.component

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import com.example.banka.R
import com.example.banka.domain.model.Money
import com.example.banka.domain.model.SavingEstimate
import com.example.banka.domain.model.SavingIcon
import com.example.banka.presentation.mapper.iconRes
import com.example.banka.presentation.ui.component.BankaCard
import com.example.banka.presentation.ui.component.BankaFieldLabel
import com.example.banka.presentation.ui.component.BankaIconBadge
import com.example.banka.presentation.ui.component.BankaPickerField
import com.example.banka.presentation.ui.component.BankaTextField
import com.example.banka.presentation.ui.format.AMOUNT_PLACEHOLDER
import com.example.banka.presentation.ui.format.CURRENCY_SYMBOL
import com.example.banka.presentation.ui.format.format
import com.example.banka.presentation.ui.format.monthsDuration
import com.example.banka.presentation.ui.format.toFullDate
import com.example.banka.presentation.ui.format.toMonthYear
import com.example.banka.presentation.ui.theme.BankaTheme
import java.time.LocalDate

private val QuickTargetSteps = listOf(500L, 1_000L, 5_000L).map(Money::ofMajor)
private const val ESTIMATE_MUTED_ALPHA = 0.75f
private const val ESTIMATE_CHIP_ALPHA = 0.12f

@Composable
fun SavingIntroCard(modifier: Modifier = Modifier) {
    BankaCard(modifier = modifier.fillMaxWidth(), contentPadding = PaddingValues(BankaTheme.spacing.md)) {
        Row(
            horizontalArrangement = Arrangement.spacedBy(BankaTheme.spacing.gutter),
            verticalAlignment = Alignment.CenterVertically
        ) {
            BankaIconBadge(
                icon = painterResource(R.drawable.ic_savings),
                containerColor = BankaTheme.colors.iconContainer
            )
            Column(verticalArrangement = Arrangement.spacedBy(BankaTheme.spacing.xxs)) {
                Text(
                    text = stringResource(R.string.new_saving_intro_title),
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.primaryContainer
                )
                Text(
                    text = stringResource(R.string.new_saving_intro_subtitle),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.secondary
                )
            }
        }
    }
}

@Composable
fun SavingNameSection(
    title: String,
    icon: SavingIcon,
    note: String,
    onTitleChange: (String) -> Unit,
    onIconSelect: (SavingIcon) -> Unit,
    onNoteChange: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    SectionCard(modifier = modifier) {
        BankaFieldLabel(text = stringResource(R.string.new_saving_name), required = true)
        Row(
            horizontalArrangement = Arrangement.spacedBy(BankaTheme.spacing.sm),
            verticalAlignment = Alignment.CenterVertically
        ) {
            BankaIconBadge(
                icon = painterResource(icon.iconRes),
                size = BankaTheme.sizes.inputHeight,
                containerColor = MaterialTheme.colorScheme.surfaceContainerHigh
            )
            BankaTextField(
                value = title,
                onValueChange = onTitleChange,
                placeholder = stringResource(R.string.new_saving_name_placeholder),
                textStyle = MaterialTheme.typography.bodyLarge,
                prominent = true,
                keyboardOptions = KeyboardOptions(
                    capitalization = KeyboardCapitalization.Sentences,
                    imeAction = ImeAction.Next
                ),
                modifier = Modifier.weight(1f)
            )
        }

        Text(
            text = stringResource(R.string.new_saving_icon),
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.secondary
        )
        Row(horizontalArrangement = Arrangement.spacedBy(BankaTheme.spacing.xs)) {
            SavingIcon.entries.forEach { option ->
                IconOption(
                    icon = painterResource(option.iconRes),
                    isSelected = option == icon,
                    onClick = { onIconSelect(option) },
                    modifier = Modifier.weight(1f)
                )
            }
        }

        BankaFieldLabel(
            text = stringResource(R.string.new_saving_note),
            hint = stringResource(R.string.unplanned_note_hint)
        )
        BankaTextField(
            value = note,
            onValueChange = onNoteChange,
            placeholder = stringResource(R.string.new_saving_note_placeholder),
            prominent = true,
            keyboardOptions = KeyboardOptions(
                capitalization = KeyboardCapitalization.Sentences,
                imeAction = ImeAction.Done
            )
        )
    }
}

@Composable
private fun IconOption(
    icon: Painter,
    isSelected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = MaterialTheme.colorScheme

    Box(
        modifier = modifier
            .aspectRatio(1f)
            .clip(MaterialTheme.shapes.medium)
            .background(if (isSelected) colors.primaryContainer else colors.surfaceContainerLow)
            .selectable(selected = isSelected, onClick = onClick, role = Role.RadioButton),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            painter = icon,
            contentDescription = null,
            tint = if (isSelected) colors.onPrimary else colors.onSurfaceVariant,
            modifier = Modifier.size(BankaTheme.sizes.navIcon)
        )
    }
}

@Composable
fun SavingAmountsSection(
    target: String,
    targetMoney: Money?,
    monthly: String,
    monthlyMoney: Money?,
    isMonthlyTooHigh: Boolean,
    suggestedMonthly: Money?,
    startDate: LocalDate,
    onTargetChange: (String) -> Unit,
    onTargetIncrease: (Money) -> Unit,
    onMonthlyChange: (String) -> Unit,
    onSliderMove: (Float) -> Unit,
    onMonthlyStep: (Boolean) -> Unit,
    onSuggestionClick: () -> Unit,
    onStartDateClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    SectionCard(modifier = modifier) {
        BankaFieldLabel(text = stringResource(R.string.new_saving_target), required = true)
        AmountField(value = target, onValueChange = onTargetChange)
        Row(horizontalArrangement = Arrangement.spacedBy(BankaTheme.spacing.sm)) {
            QuickTargetSteps.forEach { step ->
                SmallActionButton(
                    text = stringResource(R.string.new_saving_quick_add, step.format()),
                    onClick = { onTargetIncrease(step) },
                    modifier = Modifier.weight(1f)
                )
            }
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = BankaTheme.spacing.sm),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            BankaFieldLabel(text = stringResource(R.string.new_saving_monthly), required = true)
            monthlyMoney?.let {
                Text(
                    text = stringResource(R.string.new_saving_per_month, it.format()),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.primaryContainer,
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(BankaTheme.colors.iconContainer)
                        .padding(horizontal = BankaTheme.spacing.sm, vertical = BankaTheme.spacing.xxs)
                )
            }
        }
        AmountField(value = monthly, onValueChange = onMonthlyChange, isError = isMonthlyTooHigh)
        if (isMonthlyTooHigh) {
            Text(
                text = stringResource(R.string.new_saving_monthly_error),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.error
            )
        }
        MonthlySlider(
            monthly = monthlyMoney,
            target = targetMoney,
            onSliderMove = onSliderMove,
            onMonthlyStep = onMonthlyStep
        )
        AnimatedVisibility(visible = suggestedMonthly != null) {
            suggestedMonthly?.let { SuggestionRow(amount = it, onClick = onSuggestionClick) }
        }

        BankaFieldLabel(
            text = stringResource(R.string.new_saving_start_date),
            modifier = Modifier.padding(top = BankaTheme.spacing.sm)
        )
        BankaPickerField(
            text = startDate.toFullDate(),
            onClick = onStartDateClick,
            trailingIcon = painterResource(R.drawable.ic_calendar_month)
        )
    }
}

@Composable
private fun AmountField(value: String, onValueChange: (String) -> Unit, isError: Boolean = false) {
    BankaTextField(
        value = value,
        onValueChange = onValueChange,
        placeholder = AMOUNT_PLACEHOLDER,
        suffix = CURRENCY_SYMBOL,
        textStyle = BankaTheme.typography.amountCard,
        prominent = true,
        isError = isError,
        keyboardOptions = KeyboardOptions(
            keyboardType = KeyboardType.Decimal,
            imeAction = ImeAction.Done
        )
    )
}

@Composable
private fun MonthlySlider(
    monthly: Money?,
    target: Money?,
    onSliderMove: (Float) -> Unit,
    onMonthlyStep: (Boolean) -> Unit
) {
    val colors = MaterialTheme.colorScheme
    val maxMajor = target?.toBigDecimal()?.toFloat() ?: 0f
    val value = (monthly?.toBigDecimal()?.toFloat() ?: 0f).coerceIn(0f, maxMajor)

    Row(
        horizontalArrangement = Arrangement.spacedBy(BankaTheme.spacing.sm),
        verticalAlignment = Alignment.CenterVertically
    ) {
        StepButton(
            icon = painterResource(R.drawable.ic_remove),
            contentDescription = stringResource(R.string.new_saving_decrease),
            onClick = { onMonthlyStep(false) }
        )
        Slider(
            value = value,
            onValueChange = onSliderMove,
            valueRange = 0f..maxMajor.coerceAtLeast(1f),
            enabled = maxMajor > 0f,
            colors = SliderDefaults.colors(
                thumbColor = colors.primaryContainer,
                activeTrackColor = colors.primaryContainer,
                inactiveTrackColor = colors.surfaceContainerHigh
            ),
            modifier = Modifier.weight(1f)
        )
        StepButton(
            icon = painterResource(R.drawable.ic_add),
            contentDescription = stringResource(R.string.new_saving_increase),
            onClick = { onMonthlyStep(true) }
        )
    }
}

@Composable
private fun StepButton(icon: Painter, contentDescription: String, onClick: () -> Unit) {
    Box(
        modifier = Modifier
            .size(BankaTheme.sizes.badgeSmall)
            .clip(MaterialTheme.shapes.small)
            .background(MaterialTheme.colorScheme.surfaceContainerLow)
            .clickable(role = Role.Button, onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            painter = icon,
            contentDescription = contentDescription,
            tint = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.size(BankaTheme.sizes.iconSmall)
        )
    }
}

@Composable
private fun SmallActionButton(text: String, onClick: () -> Unit, modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .clip(MaterialTheme.shapes.small)
            .background(MaterialTheme.colorScheme.surfaceContainerLow)
            .clickable(role = Role.Button, onClick = onClick)
            .padding(vertical = BankaTheme.spacing.sm),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.primaryContainer
        )
    }
}

@Composable
private fun SuggestionRow(amount: Money, onClick: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(MaterialTheme.shapes.medium)
            .background(BankaTheme.colors.iconContainer)
            .clickable(role = Role.Button, onClick = onClick)
            .padding(horizontal = BankaTheme.spacing.gutter, vertical = BankaTheme.spacing.sm),
        horizontalArrangement = Arrangement.spacedBy(BankaTheme.spacing.sm),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            painter = painterResource(R.drawable.ic_bolt),
            contentDescription = null,
            tint = MaterialTheme.colorScheme.primaryContainer,
            modifier = Modifier.size(BankaTheme.sizes.iconSmall)
        )
        Text(
            text = stringResource(R.string.new_saving_suggestion, amount.format()),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.primaryContainer,
            modifier = Modifier.weight(1f)
        )
    }
}

@Composable
fun SavingEstimateCard(
    estimate: SavingEstimate?,
    monthly: Money?,
    modifier: Modifier = Modifier
) {
    val colors = MaterialTheme.colorScheme
    val onCard = colors.onPrimary
    val muted = onCard.copy(alpha = ESTIMATE_MUTED_ALPHA)

    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(MaterialTheme.shapes.extraLarge)
            .background(Brush.linearGradient(listOf(colors.primaryContainer, colors.primary)))
            .padding(BankaTheme.spacing.lg),
        verticalArrangement = Arrangement.spacedBy(BankaTheme.spacing.sm)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(BankaTheme.spacing.sm),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                painter = painterResource(R.drawable.ic_schedule),
                contentDescription = null,
                tint = colors.inversePrimary,
                modifier = Modifier.size(BankaTheme.sizes.navIcon)
            )
            Text(
                text = stringResource(R.string.new_saving_estimate_title),
                style = MaterialTheme.typography.labelSmall,
                color = colors.inversePrimary,
                modifier = Modifier.weight(1f)
            )
            estimate?.let {
                Text(
                    text = stringResource(R.string.new_saving_estimate_months, it.months),
                    style = MaterialTheme.typography.labelSmall,
                    color = onCard,
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(onCard.copy(alpha = ESTIMATE_CHIP_ALPHA))
                        .padding(horizontal = BankaTheme.spacing.sm, vertical = BankaTheme.spacing.xxs)
                )
            }
        }

        if (estimate == null || monthly == null) {
            Text(
                text = stringResource(R.string.new_saving_estimate_empty),
                style = MaterialTheme.typography.bodySmall,
                color = muted
            )
        } else {
            val duration = monthsDuration(estimate.months)
            Text(
                text = stringResource(R.string.new_saving_estimate_finish),
                style = MaterialTheme.typography.bodySmall,
                color = muted
            )
            Row(
                horizontalArrangement = Arrangement.spacedBy(BankaTheme.spacing.sm),
                verticalAlignment = Alignment.Bottom
            ) {
                Text(
                    text = duration,
                    style = BankaTheme.typography.amountCard,
                    fontWeight = FontWeight.Bold,
                    color = onCard
                )
                Text(
                    text = "(${estimate.finishMonth.toMonthYear()})",
                    style = MaterialTheme.typography.bodyMedium,
                    color = muted
                )
            }
            Text(
                text = stringResource(R.string.new_saving_estimate_hint, monthly.format(), duration),
                style = MaterialTheme.typography.bodySmall,
                color = muted
            )
        }
    }
}

@Composable
private fun SectionCard(modifier: Modifier = Modifier, content: @Composable () -> Unit) {
    BankaCard(
        modifier = modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.medium,
        contentPadding = PaddingValues(BankaTheme.spacing.md),
        verticalArrangement = Arrangement.spacedBy(BankaTheme.spacing.sm)
    ) {
        content()
    }
}