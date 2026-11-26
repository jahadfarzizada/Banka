package com.example.banka.presentation.ui.format

import com.example.banka.domain.model.Money
import java.text.DecimalFormat
import java.text.DecimalFormatSymbols
import java.time.LocalDate
import java.time.YearMonth
import java.time.format.DateTimeFormatter
import java.util.Locale

const val CURRENCY_SYMBOL = "₼"

private const val NBSP = '\u00A0'
private const val WHOLE_PATTERN = "#,##0"
private const val FRACTION_PATTERN = "#,##0.00"

private val AzLocale: Locale = Locale.forLanguageTag("az")
private val DayMonthFormatter = DateTimeFormatter.ofPattern("d MMMM", AzLocale)
private val MonthYearFormatter = DateTimeFormatter.ofPattern("LLLL yyyy", AzLocale)
private val MoneySymbols = DecimalFormatSymbols(Locale.ROOT).apply {
    groupingSeparator = NBSP
    decimalSeparator = '.'
}

fun Money.format(): String {
    val pattern = if (minorUnits % 100 == 0L) WHOLE_PATTERN else FRACTION_PATTERN
    return DecimalFormat(pattern, MoneySymbols).format(toBigDecimal()) + NBSP + CURRENCY_SYMBOL
}

fun Money.formatAsExpense(): String = "-$NBSP${format()}"

fun LocalDate.toDayMonth(): String = format(DayMonthFormatter)

fun YearMonth.toMonthYear(): String =
    format(MonthYearFormatter).replaceFirstChar { it.titlecase(AzLocale) }