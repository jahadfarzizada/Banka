package com.example.banka.presentation.screen.home.component

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.CornerSize
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import com.example.banka.R
import com.example.banka.presentation.screen.home.UnplannedExpenseForm
import com.example.banka.presentation.ui.component.BankaFieldLabel
import com.example.banka.presentation.ui.component.BankaIconBadge
import com.example.banka.presentation.ui.component.BankaPrimaryButton
import com.example.banka.presentation.ui.component.BankaTextField
import com.example.banka.presentation.ui.format.CURRENCY_SYMBOL
import com.example.banka.presentation.ui.theme.BankaTheme
import kotlinx.coroutines.launch
import com.example.banka.presentation.ui.format.AMOUNT_PLACEHOLDER


@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun UnplannedExpenseSheet(
    form: UnplannedExpenseForm,
    onAmountChange: (String) -> Unit,
    onNoteChange: (String) -> Unit,
    onSave: () -> Unit,
    onDismiss: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val scope = rememberCoroutineScope()
    val hideThen: (() -> Unit) -> Unit = { action ->
        scope.launch { sheetState.hide() }.invokeOnCompletion { action() }
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        shape = MaterialTheme.shapes.extraLarge.copy(
            bottomStart = CornerSize(0),
            bottomEnd = CornerSize(0)
        ),
        containerColor = MaterialTheme.colorScheme.surfaceContainerLowest,
        dragHandle = null
    ) {
        UnplannedExpenseSheetContent(
            form = form,
            onAmountChange = onAmountChange,
            onNoteChange = onNoteChange,
            onSave = { hideThen(onSave) },
            onClose = { hideThen(onDismiss) }
        )
    }
}

@Composable
fun UnplannedExpenseSheetContent(
    form: UnplannedExpenseForm,
    onAmountChange: (String) -> Unit,
    onNoteChange: (String) -> Unit,
    onSave: () -> Unit,
    onClose: () -> Unit,
    modifier: Modifier = Modifier
) {
    val amountFocus = remember { FocusRequester() }
    LaunchedEffect(Unit) { amountFocus.requestFocus() }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(BankaTheme.spacing.lg),
        verticalArrangement = Arrangement.spacedBy(BankaTheme.spacing.md)
    ) {
        SheetHeader(onClose = onClose)

        Column(verticalArrangement = Arrangement.spacedBy(BankaTheme.spacing.tagHorizontal)) {
            BankaFieldLabel(text = stringResource(R.string.unplanned_amount), required = true)
            BankaTextField(
                value = form.amount,
                onValueChange = onAmountChange,
                placeholder = AMOUNT_PLACEHOLDER,
                suffix = CURRENCY_SYMBOL,
                textStyle = BankaTheme.typography.amountCard,
                keyboardOptions = KeyboardOptions(
                    keyboardType = KeyboardType.Decimal,
                    imeAction = ImeAction.Next
                ),
                modifier = Modifier.focusRequester(amountFocus)
            )
        }

        Column(verticalArrangement = Arrangement.spacedBy(BankaTheme.spacing.tagHorizontal)) {
            BankaFieldLabel(
                text = stringResource(R.string.unplanned_note),
                hint = stringResource(R.string.unplanned_note_hint)
            )
            BankaTextField(
                value = form.note,
                onValueChange = onNoteChange,
                placeholder = stringResource(R.string.unplanned_note_placeholder),
                keyboardOptions = KeyboardOptions(
                    capitalization = KeyboardCapitalization.Sentences,
                    imeAction = ImeAction.Done
                ),
                keyboardActions = KeyboardActions(onDone = { if (form.canSave) onSave() })
            )
        }

        BankaPrimaryButton(
            text = stringResource(R.string.common_save),
            onClick = onSave,
            icon = painterResource(R.drawable.ic_check),
            enabled = form.canSave,
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = BankaTheme.spacing.sm)
        )
    }
}

@Composable
private fun SheetHeader(onClose: () -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(BankaTheme.spacing.gutter)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            BankaIconBadge(
                icon = painterResource(R.drawable.ic_bolt),
                size = BankaTheme.sizes.badgeSmall,
                iconSize = BankaTheme.sizes.navIcon,
                shape = CircleShape,
                contentColor = MaterialTheme.colorScheme.primary
            )
            Text(
                text = stringResource(R.string.home_unplanned_expense),
                style = MaterialTheme.typography.headlineMedium,
                modifier = Modifier
                    .weight(1f)
                    .padding(horizontal = BankaTheme.spacing.sm)
            )
            IconButton(onClick = onClose) {
                Icon(
                    painter = painterResource(R.drawable.ic_close),
                    contentDescription = stringResource(R.string.common_close),
                    tint = MaterialTheme.colorScheme.secondary,
                    modifier = Modifier.size(BankaTheme.sizes.navIcon)
                )
            }
        }
        HorizontalDivider(
            thickness = Dp.Hairline,
            color = MaterialTheme.colorScheme.surfaceContainerHigh
        )
    }
}

@Preview(name = "Planlanmamış xərc paneli", showBackground = true, widthDp = 360)
@Composable
private fun UnplannedExpenseSheetPreview() {
    BankaTheme {
        Surface(color = MaterialTheme.colorScheme.surfaceContainerLowest) {
            UnplannedExpenseSheetContent(
                form = UnplannedExpenseForm(amount = "25.50", note = "Taksi"),
                onAmountChange = {},
                onNoteChange = {},
                onSave = {},
                onClose = {}
            )
        }
    }
}