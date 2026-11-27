package com.example.banka.presentation.screen.newexpense.component

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import com.example.banka.R
import com.example.banka.domain.model.AmountType
import com.example.banka.domain.model.ExpenseCategory
import com.example.banka.domain.model.ExpenseIcon
import com.example.banka.domain.model.ExpenseTerm
import com.example.banka.presentation.mapper.drawableRes
import com.example.banka.presentation.mapper.iconRes
import com.example.banka.presentation.mapper.labelRes
import com.example.banka.presentation.screen.newexpense.Recurrence
import com.example.banka.presentation.ui.component.BankaCard
import com.example.banka.presentation.ui.component.BankaFieldLabel
import com.example.banka.presentation.ui.component.BankaFieldStyle
import com.example.banka.presentation.ui.component.BankaIconBadge
import com.example.banka.presentation.ui.component.BankaPickerField
import com.example.banka.presentation.ui.component.BankaSegmentedControl
import com.example.banka.presentation.ui.component.BankaSegmentedStyle
import com.example.banka.presentation.ui.component.BankaTextField
import com.example.banka.presentation.ui.format.AMOUNT_PLACEHOLDER
import com.example.banka.presentation.ui.format.CURRENCY_SYMBOL
import com.example.banka.presentation.ui.format.azOrdinalSuffix
import com.example.banka.presentation.ui.format.toFullDate
import com.example.banka.presentation.ui.theme.BankaShadows
import com.example.banka.presentation.ui.theme.BankaTheme
import com.example.banka.presentation.ui.theme.bankaShadow
import java.time.LocalDate

private const val LAST_PAYMENT_DAY = 31

@Composable
fun WorkspaceBadge(name: String, modifier: Modifier = Modifier) {
    val colors = MaterialTheme.colorScheme

    BankaCard(
        modifier = modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.medium,
        contentPadding = PaddingValues(BankaTheme.spacing.sm)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(BankaTheme.spacing.sm),
                verticalAlignment = Alignment.CenterVertically
            ) {
                BankaIconBadge(
                    icon = painterResource(R.drawable.ic_roofing),
                    size = BankaTheme.sizes.iconBox,
                    iconSize = BankaTheme.sizes.navIcon,
                    shape = MaterialTheme.shapes.small
                )
                Column {
                    Text(
                        text = stringResource(R.string.new_expense_workspace),
                        style = MaterialTheme.typography.labelSmall,
                        color = colors.secondary
                    )
                    Text(text = name, style = MaterialTheme.typography.labelLarge)
                }
            }
            Row(
                modifier = Modifier
                    .clip(CircleShape)
                    .background(colors.surfaceContainer)
                    .padding(horizontal = BankaTheme.spacing.sm, vertical = BankaTheme.spacing.xs),
                horizontalArrangement = Arrangement.spacedBy(BankaTheme.spacing.xs),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(BankaTheme.sizes.dot)
                        .clip(CircleShape)
                        .background(colors.primaryContainer)
                )
                Text(
                    text = stringResource(R.string.new_expense_active),
                    style = MaterialTheme.typography.labelSmall,
                    color = colors.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
fun NameSection(
    title: String,
    icon: ExpenseIcon,
    onTitleChange: (String) -> Unit,
    onIconClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(BankaTheme.spacing.tagHorizontal)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            BankaFieldLabel(text = stringResource(R.string.new_expense_name), required = true)
            Text(
                text = stringResource(R.string.new_expense_pick_icon),
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.secondary
            )
        }
        Row(
            horizontalArrangement = Arrangement.spacedBy(BankaTheme.spacing.sm),
            verticalAlignment = Alignment.CenterVertically
        ) {
            BankaTextField(
                value = title,
                onValueChange = onTitleChange,
                placeholder = stringResource(R.string.new_expense_name_placeholder),
                textStyle = MaterialTheme.typography.bodyLarge,
                prominent = true,
                keyboardOptions = KeyboardOptions(
                    capitalization = KeyboardCapitalization.Sentences,
                    imeAction = ImeAction.Done
                ),
                modifier = Modifier.weight(1f)
            )
            IconPickerButton(icon = icon, onClick = onIconClick)
        }
    }
}

@Composable
private fun IconPickerButton(icon: ExpenseIcon, onClick: () -> Unit) {
    val colors = MaterialTheme.colorScheme
    val shape = MaterialTheme.shapes.medium

    Box(
        modifier = Modifier
            .size(BankaTheme.sizes.inputHeight)
            .bankaShadow(BankaShadows.card, shape)
            .clip(shape)
            .background(colors.surfaceContainerLowest)
            .clickable(role = Role.Button, onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            painter = painterResource(icon.drawableRes),
            contentDescription = stringResource(R.string.new_expense_pick_icon),
            tint = colors.primaryContainer,
            modifier = Modifier.size(BankaTheme.sizes.icon)
        )
        Box(
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(BankaTheme.spacing.xs)
                .size(BankaTheme.sizes.editBadge)
                .clip(CircleShape)
                .background(colors.primaryContainer),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                painter = painterResource(R.drawable.ic_edit),
                contentDescription = null,
                tint = colors.onPrimary,
                modifier = Modifier.size(BankaTheme.sizes.editBadgeIcon)
            )
        }
    }
}

@Composable
fun CategorySection(
    selected: ExpenseCategory,
    options: List<ExpenseCategory>,
    onSelect: (ExpenseCategory) -> Unit,
    modifier: Modifier = Modifier
) {
    var expanded by remember { mutableStateOf(false) }

    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(BankaTheme.spacing.tagHorizontal)) {
        BankaFieldLabel(text = stringResource(R.string.new_expense_category), required = true)
        Box {
            BankaPickerField(
                text = stringResource(selected.labelRes),
                onClick = { expanded = true },
                leadingIcon = painterResource(selected.iconRes)
            )
            DropdownMenu(
                expanded = expanded,
                onDismissRequest = { expanded = false },
                containerColor = MaterialTheme.colorScheme.surfaceContainerLowest,
                shape = MaterialTheme.shapes.medium
            ) {
                options.forEach { category ->
                    DropdownMenuItem(
                        text = { Text(stringResource(category.labelRes), style = MaterialTheme.typography.bodyLarge) },
                        leadingIcon = {
                            Icon(
                                painter = painterResource(category.iconRes),
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primaryContainer
                            )
                        },
                        onClick = {
                            onSelect(category)
                            expanded = false
                        }
                    )
                }
            }
        }
    }
}

@Composable
fun ScheduleSection(
    recurrence: Recurrence,
    term: ExpenseTerm,
    onRecurrenceSelect: (Recurrence) -> Unit,
    onTermSelect: (ExpenseTerm) -> Unit,
    modifier: Modifier = Modifier
) {
    BankaCard(
        modifier = modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.medium,
        contentPadding = PaddingValues(BankaTheme.spacing.gutter),
        verticalArrangement = Arrangement.spacedBy(BankaTheme.spacing.gutter)
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(BankaTheme.spacing.tagHorizontal)) {
            BankaFieldLabel(text = stringResource(R.string.new_expense_recurrence), required = true)
            BankaSegmentedControl(
                options = Recurrence.entries,
                selected = recurrence,
                onSelect = onRecurrenceSelect,
                label = { stringResource(it.labelRes) },
                modifier = Modifier.fillMaxWidth()
            )
        }
        AnimatedVisibility(visible = recurrence == Recurrence.MONTHLY) {
            Column(verticalArrangement = Arrangement.spacedBy(BankaTheme.spacing.tagHorizontal)) {
                BankaFieldLabel(text = stringResource(R.string.new_expense_term))
                BankaSegmentedControl(
                    options = ExpenseTerm.entries,
                    selected = term,
                    onSelect = onTermSelect,
                    label = { stringResource(it.labelRes) },
                    style = BankaSegmentedStyle.Elevated,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
    }
}

@Composable
fun AmountSection(
    amount: String,
    amountType: AmountType,
    recurrence: Recurrence,
    onAmountChange: (String) -> Unit,
    onAmountTypeSelect: (AmountType) -> Unit,
    modifier: Modifier = Modifier
) {
    val labelRes = if (recurrence == Recurrence.MONTHLY) {
        R.string.new_expense_monthly_amount
    } else {
        R.string.new_expense_amount
    }

    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(BankaTheme.spacing.sm)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            BankaFieldLabel(text = stringResource(labelRes), required = true)
            BankaSegmentedControl(
                options = AmountType.entries,
                selected = amountType,
                onSelect = onAmountTypeSelect,
                label = { stringResource(it.labelRes) },
                compact = true
            )
        }
        BankaTextField(
            value = amount,
            onValueChange = onAmountChange,
            placeholder = AMOUNT_PLACEHOLDER,
            suffix = CURRENCY_SYMBOL,
            textStyle = BankaTheme.typography.amountCard,
            prominent = true,
            keyboardOptions = KeyboardOptions(
                keyboardType = KeyboardType.Decimal,
                imeAction = ImeAction.Done
            )
        )
    }
}

@Composable
fun DatesSection(
    recurrence: Recurrence,
    startDate: LocalDate,
    paymentDay: Int,
    endDate: LocalDate,
    isOpenEnded: Boolean,
    isEndDateValid: Boolean,
    onStartDateClick: () -> Unit,
    onEndDateClick: () -> Unit,
    onPaymentDaySelect: (Int) -> Unit,
    onOpenEndedChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier
) {
    val isMonthly = recurrence == Recurrence.MONTHLY

    BankaCard(
        modifier = modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.medium,
        contentPadding = PaddingValues(BankaTheme.spacing.gutter),
        verticalArrangement = Arrangement.spacedBy(BankaTheme.spacing.gutter)
    ) {
        Row(
            horizontalArrangement = Arrangement.spacedBy(BankaTheme.spacing.tagHorizontal),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                painter = painterResource(R.drawable.ic_calendar_month),
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primaryContainer,
                modifier = Modifier.size(BankaTheme.sizes.iconSmall)
            )
            Text(text = stringResource(R.string.new_expense_dates), style = MaterialTheme.typography.labelMedium)
        }

        LabeledField(
            label = stringResource(
                if (isMonthly) R.string.new_expense_start_date else R.string.new_expense_payment_date
            )
        ) {
            BankaPickerField(
                text = startDate.toFullDate(),
                onClick = onStartDateClick,
                leadingIcon = painterResource(R.drawable.ic_event_available),
                trailingIcon = null,
                style = BankaFieldStyle.Subtle
            )
        }

        if (isMonthly) {
            LabeledField(label = stringResource(R.string.new_expense_payment_day)) {
                PaymentDayPicker(selected = paymentDay, onSelect = onPaymentDaySelect)
            }
            EndDateField(
                endDate = endDate,
                isOpenEnded = isOpenEnded,
                isValid = isEndDateValid,
                onClick = onEndDateClick,
                onOpenEndedChange = onOpenEndedChange
            )
        }
    }
}

@Composable
private fun LabeledField(label: String, content: @Composable () -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(BankaTheme.spacing.xs)) {
        SmallLabel(text = label)
        content()
    }
}

@Composable
private fun SmallLabel(text: String) {
    Text(
        text = text,
        style = MaterialTheme.typography.labelSmall,
        color = MaterialTheme.colorScheme.secondary
    )
}

@Composable
private fun paymentDayLabel(day: Int): String =
    stringResource(R.string.new_expense_payment_day_value, day, day.azOrdinalSuffix())

@Composable
private fun PaymentDayPicker(selected: Int, onSelect: (Int) -> Unit) {
    var expanded by remember { mutableStateOf(false) }

    Box {
        BankaPickerField(
            text = paymentDayLabel(selected),
            onClick = { expanded = true },
            leadingIcon = painterResource(R.drawable.ic_schedule),
            style = BankaFieldStyle.Subtle
        )
        DropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false },
            containerColor = MaterialTheme.colorScheme.surfaceContainerLowest,
            shape = MaterialTheme.shapes.medium,
            modifier = Modifier.heightIn(max = BankaTheme.sizes.menuMaxHeight)
        ) {
            (1..LAST_PAYMENT_DAY).forEach { day ->
                DropdownMenuItem(
                    text = { Text(paymentDayLabel(day), style = MaterialTheme.typography.bodyMedium) },
                    onClick = {
                        onSelect(day)
                        expanded = false
                    }
                )
            }
        }
    }
}

@Composable
private fun EndDateField(
    endDate: LocalDate,
    isOpenEnded: Boolean,
    isValid: Boolean,
    onClick: () -> Unit,
    onOpenEndedChange: (Boolean) -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(BankaTheme.spacing.xs)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            SmallLabel(text = stringResource(R.string.new_expense_end_date))
            Row(
                modifier = Modifier
                    .clip(MaterialTheme.shapes.small)
                    .toggleable(value = isOpenEnded, onValueChange = onOpenEndedChange, role = Role.Checkbox),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Checkbox(
                    checked = isOpenEnded,
                    onCheckedChange = null,
                    colors = CheckboxDefaults.colors(checkedColor = MaterialTheme.colorScheme.primaryContainer)
                )
                SmallLabel(text = stringResource(R.string.new_expense_open_ended))
            }
        }
        BankaPickerField(
            text = endDate.toFullDate(),
            onClick = onClick,
            leadingIcon = painterResource(R.drawable.ic_event_busy),
            trailingIcon = null,
            style = BankaFieldStyle.Subtle,
            enabled = !isOpenEnded,
            isError = !isValid
        )
        if (!isValid) {
            Text(
                text = stringResource(R.string.new_expense_end_date_error),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.error
            )
        }
    }
}

@Composable
fun SyncInfoCard(workspaceName: String, modifier: Modifier = Modifier) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(MaterialTheme.shapes.medium)
            .background(MaterialTheme.colorScheme.surfaceContainerLow)
            .padding(BankaTheme.spacing.gutter),
        horizontalArrangement = Arrangement.spacedBy(BankaTheme.spacing.gutter)
    ) {
        Icon(
            painter = painterResource(R.drawable.ic_verified_user),
            contentDescription = null,
            tint = MaterialTheme.colorScheme.primaryContainer,
            modifier = Modifier.size(BankaTheme.sizes.navIcon)
        )
        Column(verticalArrangement = Arrangement.spacedBy(BankaTheme.spacing.xxs)) {
            Text(text = stringResource(R.string.new_expense_info_title), style = MaterialTheme.typography.labelSmall)
            Text(
                text = stringResource(R.string.new_expense_info_body, workspaceName),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.secondary
            )
        }
    }
}