package com.example.banka.presentation.screen.newincome.component

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import com.example.banka.R
import com.example.banka.domain.model.IncomeCategory
import com.example.banka.presentation.mapper.iconRes
import com.example.banka.presentation.mapper.labelRes
import com.example.banka.presentation.screen.newincome.IncomeRecurrence
import com.example.banka.presentation.ui.component.BankaCard
import com.example.banka.presentation.ui.component.BankaDropdownField
import com.example.banka.presentation.ui.component.BankaFieldLabel
import com.example.banka.presentation.ui.component.BankaFieldStyle
import com.example.banka.presentation.ui.component.BankaPickerField
import com.example.banka.presentation.ui.component.BankaSegmentedControl
import com.example.banka.presentation.ui.component.BankaTextField
import com.example.banka.presentation.ui.format.AMOUNT_PLACEHOLDER
import com.example.banka.presentation.ui.format.CURRENCY_SYMBOL
import com.example.banka.presentation.ui.format.toFullDate
import com.example.banka.presentation.ui.theme.BankaTheme
import java.time.LocalDate

@Composable
fun IncomeNameSection(title: String, onTitleChange: (String) -> Unit, modifier: Modifier = Modifier) {
    LabeledSection(modifier = modifier) {
        BankaFieldLabel(
            text = stringResource(R.string.new_income_name),
            hint = stringResource(R.string.unplanned_note_hint)
        )
        BankaTextField(
            value = title,
            onValueChange = onTitleChange,
            placeholder = stringResource(R.string.new_income_name_placeholder),
            textStyle = MaterialTheme.typography.bodyLarge,
            prominent = true,
            keyboardOptions = KeyboardOptions(
                capitalization = KeyboardCapitalization.Sentences,
                imeAction = ImeAction.Done
            )
        )
    }
}

@Composable
fun IncomeSourceSection(
    selected: IncomeCategory,
    onSelect: (IncomeCategory) -> Unit,
    modifier: Modifier = Modifier
) {
    LabeledSection(modifier = modifier) {
        BankaFieldLabel(text = stringResource(R.string.new_income_source), required = true)
        BankaDropdownField(
            selected = selected,
            options = IncomeCategory.entries,
            onSelect = onSelect,
            label = { stringResource(it.labelRes) },
            icon = { painterResource(it.iconRes) }
        )
    }
}

@Composable
fun IncomeTypeSection(
    recurrence: IncomeRecurrence,
    onSelect: (IncomeRecurrence) -> Unit,
    modifier: Modifier = Modifier
) {
    BankaCard(
        modifier = modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.medium,
        contentPadding = PaddingValues(BankaTheme.spacing.gutter),
        verticalArrangement = Arrangement.spacedBy(BankaTheme.spacing.tagHorizontal)
    ) {
        BankaFieldLabel(text = stringResource(R.string.new_income_type), required = true)
        BankaSegmentedControl(
            options = IncomeRecurrence.entries,
            selected = recurrence,
            onSelect = onSelect,
            label = { stringResource(it.labelRes) },
            modifier = Modifier.fillMaxWidth()
        )
    }
}

@Composable
fun IncomeAmountSection(
    amount: String,
    recurrence: IncomeRecurrence,
    onAmountChange: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val labelRes = if (recurrence == IncomeRecurrence.ONE_TIME) {
        R.string.new_income_amount
    } else {
        R.string.new_income_monthly_amount
    }

    LabeledSection(modifier = modifier) {
        BankaFieldLabel(text = stringResource(labelRes), required = true)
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
fun IncomeDatesSection(
    recurrence: IncomeRecurrence,
    startDate: LocalDate,
    endDate: LocalDate,
    isEndDateValid: Boolean,
    onStartDateClick: () -> Unit,
    onEndDateClick: () -> Unit,
    modifier: Modifier = Modifier
) {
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

        DateField(
            label = stringResource(
                if (recurrence == IncomeRecurrence.ONE_TIME) R.string.new_income_receive_date
                else R.string.new_income_start_date
            ),
            date = startDate,
            iconRes = R.drawable.ic_event_available,
            onClick = onStartDateClick
        )

        AnimatedVisibility(visible = recurrence == IncomeRecurrence.UNTIL_DATE) {
            Column(verticalArrangement = Arrangement.spacedBy(BankaTheme.spacing.xs)) {
                DateField(
                    label = stringResource(R.string.new_income_end_date),
                    date = endDate,
                    iconRes = R.drawable.ic_event_busy,
                    onClick = onEndDateClick,
                    isError = !isEndDateValid
                )
                if (!isEndDateValid) {
                    Text(
                        text = stringResource(R.string.new_expense_end_date_error),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.error
                    )
                }
            }
        }
    }
}

@Composable
private fun DateField(
    label: String,
    date: LocalDate,
    iconRes: Int,
    onClick: () -> Unit,
    isError: Boolean = false
) {
    Column(verticalArrangement = Arrangement.spacedBy(BankaTheme.spacing.xs)) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.secondary
        )
        BankaPickerField(
            text = date.toFullDate(),
            onClick = onClick,
            leadingIcon = painterResource(iconRes),
            trailingIcon = null,
            style = BankaFieldStyle.Subtle,
            isError = isError
        )
    }
}

@Composable
private fun LabeledSection(modifier: Modifier = Modifier, content: @Composable () -> Unit) {
    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(BankaTheme.spacing.tagHorizontal)) {
        content()
    }
}