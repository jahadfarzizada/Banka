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
private val MonthNameFormatter = DateTimeFormatter.ofPattern("LLLL", AzLocale)
private val FullDateFormatter = DateTimeFormatter.ofPattern("d MMMM yyyy", AzLocale)
private val ShortMonthFormatter = DateTimeFormatter.ofPattern("LLL", AzLocale)

private val MoneySymbols = DecimalFormatSymbols(Locale.ROOT).apply {
    groupingSeparator = NBSP
    decimalSeparator = '.'
}

fun Money.formatAmount(): String {
    val pattern = if (minorUnits % 100 == 0L) WHOLE_PATTERN else FRACTION_PATTERN
    return DecimalFormat(pattern, MoneySymbols).format(toBigDecimal())
}

fun Money.format(): String = formatAmount() + NBSP + CURRENCY_SYMBOL

fun Float.formatPercent(): String = String.format(Locale.ROOT, "%.1f%%", this * 100)
fun Money.formatAsExpense(): String = "-$NBSP${format()}"

fun LocalDate.toDayMonth(): String = format(DayMonthFormatter)

fun YearMonth.toMonthYear(): String =
    format(MonthYearFormatter).replaceFirstChar { it.titlecase(AzLocale) }


fun LocalDate.toFullDate(): String = format(FullDateFormatter)

fun Int.azOrdinalSuffix(): String {
    val lastDigit = this % 10
    val key = if (lastDigit != 0) lastDigit else (this / 10 % 10) * 10
    return when (key) {
        2, 7, 20 -> "si"
        3, 4 -> "ü"
        6 -> "sı"
        9, 10, 30 -> "u"
        else -> "i"
    }
}

fun Money.formatAsIncome(): String = "+$NBSP${format()}"


fun YearMonth.toMonthName(): String =
    format(MonthNameFormatter).replaceFirstChar { it.titlecase(AzLocale) }

fun String.uppercaseAz(): String = uppercase(AzLocale)


fun YearMonth.toShortMonthName(): String =
    format(ShortMonthFormatter).removeSuffix(".").replaceFirstChar { it.titlecase(AzLocale) }