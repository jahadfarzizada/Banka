package com.example.banka.presentation.ui.component

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.CornerSize
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.SheetValue
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import com.example.banka.R
import com.example.banka.presentation.ui.format.toShortMonthName
import com.example.banka.presentation.ui.theme.BankaTheme
import java.time.Month
import java.time.YearMonth
import kotlinx.coroutines.launch

private const val MONTHS_PER_ROW = 3

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BankaMonthPickerSheet(
    selected: YearMonth,
    current: YearMonth,
    onSelect: (YearMonth) -> Unit,
    onDismiss: () -> Unit
) {
    val sheetState = rememberBottomSheetState(
        initialValue = SheetValue.Hidden,
        enabledValues = setOf(SheetValue.Hidden, SheetValue.Expanded)
    )
    val scope = rememberCoroutineScope()
    val hideThen: (() -> Unit) -> Unit = { action ->
        scope.launch { sheetState.hide() }.invokeOnCompletion { action() }
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        shape = MaterialTheme.shapes.extraLarge.copy(bottomStart = CornerSize(0), bottomEnd = CornerSize(0)),
        containerColor = MaterialTheme.colorScheme.surfaceContainerLowest,
        dragHandle = null
    ) {
        MonthPickerContent(
            selected = selected,
            current = current,
            onSelect = { month -> hideThen { onSelect(month) } },
            onClose = { hideThen(onDismiss) }
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun MonthPickerContent(
    selected: YearMonth,
    current: YearMonth,
    onSelect: (YearMonth) -> Unit,
    onClose: () -> Unit,
    modifier: Modifier = Modifier
) {
    var year by rememberSaveable { mutableIntStateOf(selected.year) }
    val colors = MaterialTheme.colorScheme

    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(BankaTheme.spacing.lg),
        verticalArrangement = Arrangement.spacedBy(BankaTheme.spacing.md)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = stringResource(R.string.month_picker_title),
                style = MaterialTheme.typography.headlineMedium,
                modifier = Modifier.weight(1f)
            )
            IconButton(onClick = onClose) {
                Icon(
                    painter = painterResource(R.drawable.ic_close),
                    contentDescription = stringResource(R.string.common_close),
                    tint = colors.secondary,
                    modifier = Modifier.size(BankaTheme.sizes.navIcon)
                )
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = { year-- }) {
                Icon(
                    painter = painterResource(R.drawable.ic_chevron_left),
                    contentDescription = stringResource(R.string.month_picker_previous_year),
                    tint = colors.onSurfaceVariant
                )
            }
            Text(text = year.toString(), style = MaterialTheme.typography.headlineMedium)
            IconButton(onClick = { year++ }) {
                Icon(
                    painter = painterResource(R.drawable.ic_chevron_right),
                    contentDescription = stringResource(R.string.month_picker_next_year),
                    tint = colors.onSurfaceVariant
                )
            }
        }

        FlowRow(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(BankaTheme.spacing.sm),
            verticalArrangement = Arrangement.spacedBy(BankaTheme.spacing.sm),
            maxItemsInEachRow = MONTHS_PER_ROW
        ) {
            Month.entries.forEach { calendarMonth ->
                val month = YearMonth.of(year, calendarMonth)
                MonthCell(
                    month = month,
                    isSelected = month == selected,
                    isCurrent = month == current,
                    onClick = { onSelect(month) },
                    modifier = Modifier.weight(1f)
                )
            }
        }

        TextButton(
            onClick = { onSelect(current) },
            modifier = Modifier.align(Alignment.CenterHorizontally)
        ) {
            Text(
                text = stringResource(R.string.month_picker_current),
                style = MaterialTheme.typography.labelLarge,
                color = colors.primaryContainer
            )
        }
    }
}

@Composable
private fun MonthCell(
    month: YearMonth,
    isSelected: Boolean,
    isCurrent: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = MaterialTheme.colorScheme
    val shape = MaterialTheme.shapes.medium
    val containerColor = if (isSelected) colors.primaryContainer else colors.surfaceContainerLow
    val contentColor = if (isSelected) colors.onPrimary else colors.onSurface
    val borderColor = if (isCurrent && !isSelected) colors.primaryContainer else Color.Transparent

    Box(
        modifier = modifier
            .height(BankaTheme.sizes.fieldHeightSmall)
            .clip(shape)
            .background(containerColor)
            .border(Dp.Hairline, borderColor, shape)
            .selectable(selected = isSelected, onClick = onClick, role = Role.RadioButton),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = month.toShortMonthName(),
            style = MaterialTheme.typography.labelLarge,
            color = contentColor
        )
    }
}

@Preview(name = "Ay seçici", showBackground = true, widthDp = 360)
@Composable
private fun MonthPickerPreview() {
    BankaTheme {
        Surface(color = MaterialTheme.colorScheme.surfaceContainerLowest) {
            MonthPickerContent(
                selected = YearMonth.of(2026, 9),
                current = YearMonth.of(2026, 11),
                onSelect = {},
                onClose = {}
            )
        }
    }
}