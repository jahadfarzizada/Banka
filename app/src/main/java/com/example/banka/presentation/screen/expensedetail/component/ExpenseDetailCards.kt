package com.example.banka.presentation.screen.expensedetail.component

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import com.example.banka.R
import com.example.banka.core.ui.asString
import com.example.banka.domain.model.Expense
import com.example.banka.domain.model.ExpenseDetail
import com.example.banka.domain.model.Schedule
import com.example.banka.presentation.mapper.displayTitle
import com.example.banka.presentation.mapper.drawableRes
import com.example.banka.presentation.mapper.iconRes
import com.example.banka.presentation.mapper.labelRes
import com.example.banka.presentation.mapper.summary
import com.example.banka.presentation.ui.component.BankaCard
import com.example.banka.presentation.ui.component.BankaCircleIconButton
import com.example.banka.presentation.ui.component.BankaIconBadge
import com.example.banka.presentation.ui.format.formatAsExpense
import com.example.banka.presentation.ui.format.toFullDate
import com.example.banka.presentation.ui.theme.BankaTheme

@Composable
fun ExpenseHeroCard(expense: Expense, modifier: Modifier = Modifier) {
    val colors = MaterialTheme.colorScheme

    BankaCard(modifier = modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            BankaIconBadge(
                icon = painterResource(expense.icon.drawableRes),
                size = BankaTheme.sizes.detailIcon,
                iconSize = BankaTheme.sizes.iconLarge,
                shape = CircleShape,
                containerColor = BankaTheme.colors.iconContainer,
                contentColor = colors.primary
            )
            Text(
                text = expense.displayTitle().asString(),
                style = MaterialTheme.typography.headlineMedium,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(top = BankaTheme.spacing.md)
            )
            Text(
                text = expense.schedule.summary().asString(),
                style = MaterialTheme.typography.labelMedium,
                color = colors.onSurfaceVariant,
                modifier = Modifier.padding(top = BankaTheme.spacing.xs)
            )
            Text(
                text = expense.amount.formatAsExpense(),
                style = MaterialTheme.typography.displayMedium,
                modifier = Modifier.padding(top = BankaTheme.spacing.md)
            )
        }
    }
}

@Composable
fun ExpenseInfoCard(detail: ExpenseDetail, modifier: Modifier = Modifier) {
    val expense = detail.expense

    BankaCard(
        modifier = modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.large,
        contentPadding = PaddingValues(horizontal = BankaTheme.spacing.md, vertical = BankaTheme.spacing.xs)
    ) {
        DetailRow(label = stringResource(R.string.new_expense_category)) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(BankaTheme.spacing.xs),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    painter = painterResource(expense.category.iconRes),
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(BankaTheme.sizes.iconSmall)
                )
                Text(text = stringResource(expense.category.labelRes), style = MaterialTheme.typography.labelLarge)
            }
        }
        DetailDivider()

        when (val schedule = expense.schedule) {
            is Schedule.OneTime -> {
                DetailRow(stringResource(R.string.expense_detail_date), schedule.date.toFullDate())
            }
            is Schedule.Monthly -> {
                DetailRow(stringResource(R.string.expense_detail_start_date), schedule.startDate.toFullDate())
                DetailDivider()
                DetailRow(
                    label = stringResource(R.string.new_expense_end_date),
                    value = schedule.endDate?.toFullDate() ?: stringResource(R.string.new_expense_open_ended)
                )
            }
        }
        DetailDivider()

        DetailRow(stringResource(R.string.new_expense_workspace), detail.workspaceName)
    }
}

@Composable
private fun DetailRow(label: String, value: String) {
    DetailRow(label = label) {
        Text(text = value, style = MaterialTheme.typography.labelLarge)
    }
}

@Composable
private fun DetailRow(label: String, value: @Composable () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = BankaTheme.spacing.sm),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        value()
    }
}

@Composable
private fun DetailDivider() {
    HorizontalDivider(thickness = Dp.Hairline, color = MaterialTheme.colorScheme.surfaceContainerHigh)
}

@Composable
fun ExpenseMoreMenu(onDeleteClick: () -> Unit) {
    var expanded by remember { mutableStateOf(false) }
    val errorColor = MaterialTheme.colorScheme.error

    Box {
        BankaCircleIconButton(
            icon = painterResource(R.drawable.ic_more_horiz),
            contentDescription = stringResource(R.string.expense_detail_more),
            onClick = { expanded = true }
        )
        DropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false },
            containerColor = MaterialTheme.colorScheme.surfaceContainerLowest,
            shape = MaterialTheme.shapes.medium
        ) {
            DropdownMenuItem(
                text = { Text(stringResource(R.string.expense_detail_delete), color = errorColor) },
                leadingIcon = {
                    Icon(painter = painterResource(R.drawable.ic_delete), contentDescription = null, tint = errorColor)
                },
                onClick = {
                    expanded = false
                    onDeleteClick()
                }
            )
        }
    }
}

@Composable
fun DeleteExpenseDialog(
    expenseTitle: String,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = MaterialTheme.colorScheme.surfaceContainerLowest,
        title = { Text(stringResource(R.string.expense_detail_delete_title)) },
        text = { Text(stringResource(R.string.expense_detail_delete_message, expenseTitle)) },
        confirmButton = {
            TextButton(onClick = onConfirm) {
                Text(stringResource(R.string.expense_detail_delete), color = MaterialTheme.colorScheme.error)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text(stringResource(R.string.common_cancel)) }
        }
    )
}