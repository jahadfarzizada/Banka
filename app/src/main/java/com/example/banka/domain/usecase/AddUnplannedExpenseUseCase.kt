package com.example.banka.domain.usecase

import com.example.banka.domain.model.AmountType
import com.example.banka.domain.model.Expense
import com.example.banka.domain.model.ExpenseCategory
import com.example.banka.domain.model.ExpenseIcon
import com.example.banka.domain.model.Schedule
import com.example.banka.domain.model.Money
import java.time.Clock
import java.time.LocalDate
import javax.inject.Inject

class AddUnplannedExpenseUseCase @Inject constructor(
    private val addExpense: AddExpenseUseCase,
    private val clock: Clock
) {
    suspend operator fun invoke(amount: Money, note: String): Long = addExpense(
        Expense(
            id = 0,
            workspaceId = 0,
            title = note.trim(),
            icon = ExpenseIcon.BOLT,
            category = ExpenseCategory.UNPLANNED,
            amount = amount,
            schedule = Schedule.OneTime(LocalDate.now(clock)),
            amountType = AmountType.FIXED,
            term = null
        )
    )
}