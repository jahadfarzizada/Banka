package com.example.banka.presentation.screen.newexpense
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Checkbox
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenu
import androidx.compose.material3.ExposedDropdownMenuAnchorType
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.banka.presentation.ui.theme.BankaTheme
import java.time.LocalDate
import java.time.ZoneOffset
import java.time.format.DateTimeFormatter
import kotlin.time.Instant
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material.icons.filled.ShoppingCart
import com.example.banka.core.ui.ObserveAsEvents

@Composable
fun NewExpenseRoute(
    onBack: () -> Unit,
    viewModel: NewExpenseViewModel = hiltViewModel()
) {
    val state by viewModel.state.collectAsStateWithLifecycle()

    NewExpenseScreen(
        state = state,
        onIntent = viewModel::onIntent,
        onBack = onBack
    )
}

@Composable
fun NewExpenseScreen(
    state: NewExpenseState,
    onIntent: (NewExpenseIntent) -> Unit,
    onBack: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        TextButton(onClick = onBack) {
            Text("Geri")
        }

        Text(
            text = "Yeni xərc",
            style = MaterialTheme.typography.headlineSmall
        )

        OutlinedTextField(
            value = state.title,
            onValueChange = { title ->
                onIntent(NewExpenseIntent.TitleChanged(title))
            },
            label = { Text("Xərcin adı") },
            singleLine = true,
            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next),
            modifier = Modifier.fillMaxWidth()
        )

        CategorySelector(
            selected = state.category,
            onSelected = { category ->
                onIntent(NewExpenseIntent.CategoryChanged(category))
            }
        )

        ExpenseIconSelector(
            selectedKey = state.iconKey,
            onSelected = { key ->
                onIntent(NewExpenseIntent.IconChanged(key))
            }
        )

        RecurrenceSelector(
            selected = state.recurrence,
            onSelected = { recurrence ->
                onIntent(NewExpenseIntent.RecurrenceChanged(recurrence))
            }
        )

        DebtTermSelector(
            selected = state.debtTerm,
            onSelected = { term ->
                onIntent(NewExpenseIntent.DebtTermChanged(term))
            }
        )

        PaymentTypeSelector(
            selected = state.paymentType,
            onSelected = { type ->
                onIntent(NewExpenseIntent.PaymentTypeChanged(type))
            }
        )

        OutlinedTextField(
            value = state.monthlyAmountInput,
            onValueChange = { input ->
                onIntent(NewExpenseIntent.MonthlyAmountChanged(input))
            },
            label = { Text("Aylıq məbləğ (AZN)") },
            singleLine = true,
            keyboardOptions = KeyboardOptions(
                keyboardType = KeyboardType.Decimal,
                imeAction = ImeAction.Done
            ),
            modifier = Modifier.fillMaxWidth()
        )

        ExpenseDateField(
            label = "Başlanğıc tarixi *",
            selected = state.startDate,
            onSelected = { date ->
                onIntent(NewExpenseIntent.StartDateChanged(date))
            }
        )

        Text(
            text = "Əlavə seçimlər",
            style = MaterialTheme.typography.titleMedium
        )

        ExpenseOptionRow(
            title = "Ertələmək mümkündür",
            description = "Çətinlik olduqda ödəniş cədvəlini dəyişməyə icazə verir",
            checked = state.canReschedule,
            onCheckedChange = { checked ->
                onIntent(NewExpenseIntent.CanRescheduleChanged(checked))
            }
        )

        ExpenseOptionRow(
            title = "Ödənişi ertələmək mümkündür",
            description = "Cari ayın ödənişini növbəti aya keçirməyə icazə verir",
            checked = state.canDeferPaymentToNextMonth,
            onCheckedChange = { checked ->
                onIntent(NewExpenseIntent.CanDeferPaymentToNextMonthChanged(checked))
            }
        )

        if (state.recurrence == ExpenseRecurrence.MONTHLY) {
            MonthlyPaymentDaySelector(
                selectedDay = state.monthlyPaymentDay,
                onDaySelected = { day ->
                    onIntent(NewExpenseIntent.MonthlyPaymentDayChanged(day))
                }
            )
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .toggleable(
                    value = state.isOpenEnded,
                    role = Role.Checkbox,
                    onValueChange = { checked ->
                        onIntent(NewExpenseIntent.OpenEndedChanged(checked))
                    }
                ),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Checkbox(
                checked = state.isOpenEnded,
                onCheckedChange = null
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text("Müddətsiz")
        }

        ExpenseDateField(
            label = "Bitmə tarixi",
            selected = state.endDate,
            enabled = !state.isOpenEnded,
            onSelected = { date ->
                onIntent(NewExpenseIntent.EndDateChanged(date))
            }
        )
    }
}

private val monthlyPaymentDays = listOf(1, 5, 10, 15, 18, 20, 25)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun MonthlyPaymentDaySelector(
    selectedDay: Int?,
    onDaySelected: (Int) -> Unit
) {
    var expanded by remember { mutableStateOf(false) }

    ExposedDropdownMenuBox(
        expanded = expanded,
        onExpandedChange = { expanded = it }
    ) {
        OutlinedTextField(
            value = selectedDay?.toString().orEmpty(),
            onValueChange = {},
            readOnly = true,
            singleLine = true,
            label = { Text("Aylıq ödəniş günü") },
            placeholder = { Text("Gün seçin") },
            trailingIcon = {
                ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded)
            },
            modifier = Modifier
                .fillMaxWidth()
                .menuAnchor(ExposedDropdownMenuAnchorType.PrimaryNotEditable)
        )

        ExposedDropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false }
        ) {
            monthlyPaymentDays.forEach { day ->
                DropdownMenuItem(
                    text = { Text(day.toString()) },
                    onClick = {
                        onDaySelected(day)
                        expanded = false
                    }
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ExpenseDateField(
    label: String,
    selected: LocalDate?,
    onSelected: (LocalDate) -> Unit,
    enabled: Boolean = true
) {
    var showPicker by rememberSaveable { mutableStateOf(false) }
    val formatter = remember { DateTimeFormatter.ofPattern("dd.MM.yyyy") }

    Column(modifier = Modifier.fillMaxWidth()) {
        Text(
            text = "Başlanğıc tarixi *",
            style = MaterialTheme.typography.labelLarge
        )

        OutlinedButton(
            onClick = { showPicker = true },
            enabled = enabled,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(selected?.format(formatter) ?: "Tarix seçin")
        }
    }

    if (showPicker) {
        val pickerState = rememberDatePickerState(
            initialSelectedDateMillis = selected
                ?.atStartOfDay(ZoneOffset.UTC)
                ?.toInstant()
                ?.toEpochMilli()
        )

        DatePickerDialog(
            onDismissRequest = { showPicker = false },
            confirmButton = {
                TextButton(
                    enabled = pickerState.selectedDateMillis != null,
                    onClick = {
                        pickerState.selectedDateMillis?.let { millis ->
                            val date = java.time.Instant.ofEpochMilli(millis)
                                .atZone(ZoneOffset.UTC)
                                .toLocalDate()

                            onSelected(date)
                            showPicker = false
                        }
                    }
                ) {
                    Text("Təsdiqlə")
                }
            },
            dismissButton = {
                TextButton(onClick = { showPicker = false }) {
                    Text("Ləğv et")
                }
            }
        ) {
            DatePicker(state = pickerState)
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun CategorySelector(
    selected: ExpenseCategory?,
    onSelected: (ExpenseCategory) -> Unit
) {
    var expanded by remember { mutableStateOf(false) }

    ExposedDropdownMenuBox(
        expanded = expanded,
        onExpandedChange = { expanded = it }
    ) {
        OutlinedTextField(
            value = selected?.displayName().orEmpty(),
            onValueChange = {},
            readOnly = true,
            singleLine = true,
            label = { Text("Kateqoriya *") },
            placeholder = { Text("Kateqoriya seçin") },
            trailingIcon = {
                ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded)
            },
            modifier = Modifier
                .fillMaxWidth()
                .menuAnchor(ExposedDropdownMenuAnchorType.PrimaryNotEditable)
        )

        ExposedDropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false }
        ) {
            ExpenseCategory.entries.forEach { category ->
                DropdownMenuItem(
                    text = { Text(category.displayName()) },
                    onClick = {
                        onSelected(category)
                        expanded = false
                    }
                )
            }
        }
    }
}

private fun ExpenseCategory.displayName(): String = when (this) {
    ExpenseCategory.CREDIT -> "Kredit"
    ExpenseCategory.PERSONAL_DEBT -> "Əl borcu"
    ExpenseCategory.UTILITY -> "Kommunal"
    ExpenseCategory.SUBSCRIPTION -> "Abunəlik"
    ExpenseCategory.OTHER -> "Digər"
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun RecurrenceSelector(
    selected: ExpenseRecurrence,
    onSelected: (ExpenseRecurrence) -> Unit
) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Text(
            text = "Təkrarlanma",
            style = MaterialTheme.typography.labelLarge
        )

        SingleChoiceSegmentedButtonRow(
            modifier = Modifier.fillMaxWidth()
        ) {
            ExpenseRecurrence.entries.forEachIndexed { index, recurrence ->
                SegmentedButton(
                    selected = selected == recurrence,
                    onClick = { onSelected(recurrence) },
                    shape = SegmentedButtonDefaults.itemShape(
                        index = index,
                        count = ExpenseRecurrence.entries.size
                    )
                ) {
                    Text(
                        when (recurrence) {
                            ExpenseRecurrence.MONTHLY -> "Aylıq"
                            ExpenseRecurrence.ONE_TIME -> "Birdəfəlik"
                        }
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun DebtTermSelector(
    selected: DebtTerm?,
    onSelected: (DebtTerm) -> Unit
) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Text(
            text = "Müddət",
            style = MaterialTheme.typography.labelLarge
        )

        SingleChoiceSegmentedButtonRow(
            modifier = Modifier.fillMaxWidth()
        ) {
            DebtTerm.entries.forEachIndexed { index, term ->
                SegmentedButton(
                    selected = selected == term,
                    onClick = { onSelected(term) },
                    shape = SegmentedButtonDefaults.itemShape(
                        index = index,
                        count = DebtTerm.entries.size
                    )
                ) {
                    Text(
                        when (term) {
                            DebtTerm.SHORT_TERM -> "Qısamüddətli"
                            DebtTerm.LONG_TERM -> "Uzunmüddətli"
                        }
                    )
                }
            }
        }
    }
}

@Composable
private fun ExpenseOptionRow(
    title: String,
    description: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .toggleable(
                value = checked,
                role = Role.Checkbox,
                onValueChange = onCheckedChange
            )
            .padding(vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Checkbox(
            checked = checked,
            onCheckedChange = null
        )

        Spacer(modifier = Modifier.width(12.dp))

        Column {
            Text(
                text = title,
                style = MaterialTheme.typography.bodyLarge
            )
            Text(
                text = description,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun PaymentTypeSelector(
    selected: PaymentType?,
    onSelected: (PaymentType) -> Unit
) {
    SingleChoiceSegmentedButtonRow(
        modifier = Modifier.fillMaxWidth()
    ) {
        PaymentType.entries.forEachIndexed { index, type ->
            SegmentedButton(
                selected = selected == type,
                onClick = { onSelected(type) },
                shape = SegmentedButtonDefaults.itemShape(
                    index = index,
                    count = PaymentType.entries.size
                )
            ) {
                Text(
                    when (type) {
                        PaymentType.FIXED -> "Sabit"
                        PaymentType.VARIABLE -> "Dəyişən"
                    }
                )
            }
        }
    }
}

private data class ExpenseIconOption(
    val key: String,
    val label: String,
    val icon: ImageVector
)

private val expenseIconOptions = listOf(
    ExpenseIconOption("phone", "Telefon", Icons.Default.Phone),
    ExpenseIconOption("home", "Ev", Icons.Default.Home),
    ExpenseIconOption("shopping_cart", "Alış-veriş", Icons.Default.ShoppingCart)
)

@Composable
private fun ExpenseIconSelector(
    selectedKey: String?,
    onSelected: (String) -> Unit
) {
    var expanded by remember { mutableStateOf(false) }
    val selected = expenseIconOptions.find { it.key == selectedKey }

    Box {
        OutlinedButton(onClick = { expanded = true }) {
            if (selected != null) {
                Icon(imageVector = selected.icon, contentDescription = null)
                Spacer(modifier = Modifier.width(8.dp))
            }
            Text(selected?.label ?: "İkon seçin")
        }

        DropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false }
        ) {
            expenseIconOptions.forEach { option ->
                DropdownMenuItem(
                    text = { Text(option.label) },
                    leadingIcon = {
                        Icon(imageVector = option.icon, contentDescription = null)
                    },
                    onClick = {
                        onSelected(option.key)
                        expanded = false
                    }
                )
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun NewExpenseScreenPreview() {
    BankaTheme {
        NewExpenseScreen(
            state = NewExpenseState(
                title = "İpoteka",
                monthlyAmountInput = "450,50"
            ),
            onIntent = {},
            onBack = {}
        )
    }
}