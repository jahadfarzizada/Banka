package com.example.banka.domain.model

import java.time.LocalDate
import java.time.YearMonth

enum class ExpenseCategory { UTILITIES, CREDIT, PERSONAL_DEBT, SUBSCRIPTION, OTHER, UNPLANNED }

enum class ExpenseIcon { BOLT, FIRE, LOTTERY, BANK, CARD, CATEGORY, PHONE, CAR, HOME }
enum class AmountType { FIXED, VARIABLE }

enum class ExpenseTerm { SHORT, LONG }



data class Expense(
    val id: Long,
    val workspaceId: Long,
    val title: String,
    val icon: ExpenseIcon,
    val category: ExpenseCategory,
    val amount: Money,
    val schedule: Schedule,
    val amountType: AmountType,
    val term: ExpenseTerm?
)

data class ExpenseOccurrence(
    val expense: Expense,
    val date: LocalDate
)

data class MonthlyBudget(
    val workspace: Workspace,
    val month: YearMonth,
    val summary: BudgetSummary,
    val expenses: List<ExpenseOccurrence>
)

data class ExpenseDetail(
    val expense: Expense,
    val workspaceName: String
)