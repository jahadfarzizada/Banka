package com.example.banka.presentation.screen.savingdetail.component

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.CornerSize
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.SheetValue
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
import com.example.banka.R
import com.example.banka.presentation.screen.savingdetail.SavingEntrySheet
import com.example.banka.presentation.ui.component.BankaFieldLabel
import com.example.banka.presentation.ui.component.BankaPrimaryButton
import com.example.banka.presentation.ui.component.BankaTextField
import com.example.banka.presentation.ui.format.AMOUNT_PLACEHOLDER
import com.example.banka.presentation.ui.format.CURRENCY_SYMBOL
import com.example.banka.presentation.ui.theme.BankaTheme
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SavingEntryBottomSheet(
    sheet: SavingEntrySheet,
    canConfirm: Boolean,
    onAmountChange: (String) -> Unit,
    onNoteChange: (String) -> Unit,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit
) {
    val sheetState = rememberBottomSheetState(
        initialValue = SheetValue.Hidden,
        enabledValues = setOf(SheetValue.Hidden, SheetValue.Expanded)
    )
    val scope = rememberCoroutineScope()

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        shape = MaterialTheme.shapes.extraLarge.copy(bottomStart = CornerSize(0), bottomEnd = CornerSize(0)),
        containerColor = MaterialTheme.colorScheme.surfaceContainerLowest
    ) {
        SavingEntrySheetContent(
            sheet = sheet,
            canConfirm = canConfirm,
            onAmountChange = onAmountChange,
            onNoteChange = onNoteChange,
            onConfirm = {
                scope.launch { sheetState.hide() }.invokeOnCompletion { onConfirm() }
            }
        )
    }
}

@Composable
fun SavingEntrySheetContent(
    sheet: SavingEntrySheet,
    canConfirm: Boolean,
    onAmountChange: (String) -> Unit,
    onNoteChange: (String) -> Unit,
    onConfirm: () -> Unit,
    modifier: Modifier = Modifier
) {
    val isDeposit = sheet is SavingEntrySheet.Deposit

    Column(
        modifier = modifier
            .fillMaxWidth()
            .imePadding()
            .padding(horizontal = BankaTheme.spacing.lg)
            .padding(bottom = BankaTheme.spacing.lg),
        verticalArrangement = Arrangement.spacedBy(BankaTheme.spacing.md)
    ) {
        Text(
            text = stringResource(
                if (isDeposit) R.string.saving_sheet_deposit_title else R.string.saving_sheet_skip_title
            ),
            style = MaterialTheme.typography.headlineMedium
        )

        if (sheet is SavingEntrySheet.Deposit) {
            Column(verticalArrangement = Arrangement.spacedBy(BankaTheme.spacing.tagHorizontal)) {
                BankaFieldLabel(text = stringResource(R.string.saving_sheet_amount), required = true)
                BankaTextField(
                    value = sheet.amount,
                    onValueChange = onAmountChange,
                    placeholder = AMOUNT_PLACEHOLDER,
                    suffix = CURRENCY_SYMBOL,
                    textStyle = BankaTheme.typography.amountCard,
                    prominent = true,
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Decimal,
                        imeAction = ImeAction.Next
                    )
                )
            }
        } else {
            Text(
                text = stringResource(R.string.saving_sheet_skip_hint),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.secondary
            )
        }

        Column(verticalArrangement = Arrangement.spacedBy(BankaTheme.spacing.tagHorizontal)) {
            BankaFieldLabel(
                text = stringResource(R.string.saving_sheet_note),
                hint = stringResource(R.string.unplanned_note_hint)
            )
            BankaTextField(
                value = sheet.note,
                onValueChange = onNoteChange,
                placeholder = stringResource(
                    if (isDeposit) R.string.saving_sheet_deposit_note_placeholder
                    else R.string.saving_sheet_skip_note_placeholder
                ),
                prominent = true,
                keyboardOptions = KeyboardOptions(
                    capitalization = KeyboardCapitalization.Sentences,
                    imeAction = ImeAction.Done
                )
            )
        }

        BankaPrimaryButton(
            text = stringResource(
                if (isDeposit) R.string.saving_sheet_deposit_confirm else R.string.saving_sheet_skip_confirm
            ),
            onClick = onConfirm,
            icon = painterResource(if (isDeposit) R.drawable.ic_add_circle else R.drawable.ic_pause),
            enabled = canConfirm,
            modifier = Modifier.fillMaxWidth()
        )
    }
}

@Preview(name = "Pul əlavə et", showBackground = true, widthDp = 360)
@Composable
private fun DepositSheetPreview() {
    BankaTheme {
        Surface(color = MaterialTheme.colorScheme.surfaceContainerLowest) {
            SavingEntrySheetContent(
                sheet = SavingEntrySheet.Deposit(amount = "250", note = "Bonusdan"),
                canConfirm = true,
                onAmountChange = {},
                onNoteChange = {},
                onConfirm = {}
            )
        }
    }
}

@Preview(name = "Ayı ertələ", showBackground = true, widthDp = 360)
@Composable
private fun SkipSheetPreview() {
    BankaTheme {
        Surface(color = MaterialTheme.colorScheme.surfaceContainerLowest) {
            SavingEntrySheetContent(
                sheet = SavingEntrySheet.Skip(note = "Novruz bayramı"),
                canConfirm = true,
                onAmountChange = {},
                onNoteChange = {},
                onConfirm = {}
            )
        }
    }
}