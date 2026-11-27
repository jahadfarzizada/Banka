package com.example.banka.presentation.screen.newexpense.component

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.SheetValue
import androidx.compose.material3.Text
import androidx.compose.material3.rememberBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import com.example.banka.R
import com.example.banka.domain.model.ExpenseIcon
import com.example.banka.presentation.mapper.drawableRes
import com.example.banka.presentation.ui.component.BankaIconBadge
import com.example.banka.presentation.ui.theme.BankaTheme
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun IconPickerSheet(
    selected: ExpenseIcon,
    onSelect: (ExpenseIcon) -> Unit,
    onDismiss: () -> Unit
) {
    val colors = MaterialTheme.colorScheme
    val sheetState = rememberBottomSheetState(
        initialValue = SheetValue.Hidden,
        enabledValues = setOf(SheetValue.Hidden, SheetValue.Expanded)
    )
    val scope = rememberCoroutineScope()

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = colors.surfaceContainerLowest
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = BankaTheme.spacing.lg)
                .padding(bottom = BankaTheme.spacing.lg),
            verticalArrangement = Arrangement.spacedBy(BankaTheme.spacing.md)
        ) {
            Text(
                text = stringResource(R.string.new_expense_pick_icon),
                style = MaterialTheme.typography.headlineMedium
            )
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(BankaTheme.spacing.gutter),
                verticalArrangement = Arrangement.spacedBy(BankaTheme.spacing.gutter)
            ) {
                ExpenseIcon.entries.forEach { icon ->
                    val isSelected = icon == selected
                    BankaIconBadge(
                        icon = painterResource(icon.drawableRes),
                        size = BankaTheme.sizes.inputHeight,
                        containerColor = if (isSelected) colors.primaryContainer else colors.surfaceContainerLow,
                        contentColor = if (isSelected) colors.onPrimary else colors.primaryContainer,
                        modifier = Modifier
                            .clip(MaterialTheme.shapes.medium)
                            .clickable {
                                scope.launch { sheetState.hide() }.invokeOnCompletion { onSelect(icon) }
                            }
                    )
                }
            }
        }
    }
}