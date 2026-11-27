package com.example.banka.presentation.mapper

import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import com.example.banka.R
import com.example.banka.core.ui.UiText
import com.example.banka.domain.model.Income
import com.example.banka.domain.model.IncomeCategory
import com.example.banka.domain.model.Schedule

@get:StringRes
val IncomeCategory.labelRes: Int
    get() = when (this) {
        IncomeCategory.MAIN_JOB -> R.string.income_category_main_job
        IncomeCategory.SIDE_JOB -> R.string.income_category_side_job
        IncomeCategory.BUSINESS -> R.string.income_category_business
        IncomeCategory.OTHER -> R.string.income_category_other
    }

@get:DrawableRes
val IncomeCategory.iconRes: Int
    get() = when (this) {
        IncomeCategory.MAIN_JOB -> R.drawable.ic_work
        IncomeCategory.SIDE_JOB -> R.drawable.ic_work_history
        IncomeCategory.BUSINESS -> R.drawable.ic_storefront
        IncomeCategory.OTHER -> R.drawable.ic_category
    }

@get:StringRes
val Income.recurrenceLabelRes: Int
    get() = when (val schedule = schedule) {
        is Schedule.OneTime -> R.string.income_recurrence_one_time
        is Schedule.Monthly ->
            if (schedule.endDate == null) R.string.income_recurrence_permanent
            else R.string.income_recurrence_until
    }

fun Income.displayTitle(): UiText =
    title.takeIf { it.isNotBlank() }
        ?.let(UiText::Dynamic)
        ?: UiText.Resource(category.labelRes)