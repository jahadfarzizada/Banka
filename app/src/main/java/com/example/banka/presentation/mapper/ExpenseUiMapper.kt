package com.example.banka.presentation.mapper

import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import com.example.banka.R
import com.example.banka.core.ui.UiText
import com.example.banka.domain.model.AmountType
import com.example.banka.domain.model.Expense
import com.example.banka.domain.model.ExpenseCategory
import com.example.banka.domain.model.ExpenseIcon
import com.example.banka.domain.model.ExpenseOccurrence
import com.example.banka.domain.model.Schedule
import com.example.banka.domain.model.ExpenseTerm
import com.example.banka.presentation.screen.home.HomeExpenseCategory
import com.example.banka.presentation.screen.home.HomeExpenseItem
import com.example.banka.presentation.ui.format.azOrdinalSuffix

fun ExpenseOccurrence.toHomeItem() = HomeExpenseItem(
    id = expense.id,
    title = expense.displayTitle(),
    iconRes = expense.icon.drawableRes,
    date = date,
    category = HomeExpenseCategory(
        label = UiText.Resource(expense.category.labelRes),
        iconRes = expense.category.iconRes
    ),
    attributes = expense.attributes(),
    amount = expense.amount
)

fun Expense.displayTitle(): UiText =
    title.takeIf { it.isNotBlank() }
        ?.let(UiText::Dynamic)
        ?: UiText.Resource(R.string.home_unplanned_expense)

fun Schedule.summary(): UiText = when (this) {
    is Schedule.OneTime -> UiText.Resource(R.string.attribute_one_time)
    is Schedule.Monthly -> UiText.Resource(
        R.string.new_expense_payment_day_value,
        listOf(paymentDay, paymentDay.azOrdinalSuffix())
    )
}

private fun Expense.attributes(): List<UiText> = buildList {
    add(
        UiText.Resource(
            if (schedule is Schedule.Monthly) R.string.attribute_monthly
            else R.string.attribute_one_time
        )
    )
    add(UiText.Resource(amountType.labelRes))
    term?.let { add(UiText.Resource(it.labelRes)) }
}

@get:DrawableRes
val ExpenseIcon.drawableRes: Int
    get() = when (this) {
        ExpenseIcon.BOLT -> R.drawable.ic_bolt
        ExpenseIcon.FIRE -> R.drawable.ic_local_fire_department
        ExpenseIcon.LOTTERY -> R.drawable.ic_confirmation_number
        ExpenseIcon.BANK -> R.drawable.ic_account_balance
        ExpenseIcon.CARD -> R.drawable.ic_credit_card
        ExpenseIcon.CATEGORY -> R.drawable.ic_category
        ExpenseIcon.PHONE -> R.drawable.ic_smartphone
        ExpenseIcon.CAR -> R.drawable.ic_directions_car
        ExpenseIcon.HOME -> R.drawable.ic_home
    }

@get:StringRes
val ExpenseCategory.labelRes: Int
    get() = when (this) {
        ExpenseCategory.UTILITIES -> R.string.category_utilities
        ExpenseCategory.CREDIT -> R.string.category_credit
        ExpenseCategory.PERSONAL_DEBT -> R.string.category_personal_debt
        ExpenseCategory.SUBSCRIPTION -> R.string.category_subscription
        ExpenseCategory.OTHER -> R.string.category_other
        ExpenseCategory.UNPLANNED -> R.string.category_unplanned
    }

@get:DrawableRes
val ExpenseCategory.iconRes: Int
    get() = when (this) {
        ExpenseCategory.UTILITIES, ExpenseCategory.UNPLANNED -> R.drawable.ic_bolt
        ExpenseCategory.CREDIT -> R.drawable.ic_credit_card
        ExpenseCategory.PERSONAL_DEBT -> R.drawable.ic_account_balance_wallet
        ExpenseCategory.SUBSCRIPTION -> R.drawable.ic_receipt_long
        ExpenseCategory.OTHER -> R.drawable.ic_category
    }

@get:StringRes
val ExpenseTerm.labelRes: Int
    get() = when (this) {
        ExpenseTerm.SHORT -> R.string.attribute_short_term
        ExpenseTerm.LONG -> R.string.attribute_long_term
    }

@get:StringRes
val AmountType.labelRes: Int
    get() = when (this) {
        AmountType.FIXED -> R.string.attribute_fixed
        AmountType.VARIABLE -> R.string.attribute_variable
    }