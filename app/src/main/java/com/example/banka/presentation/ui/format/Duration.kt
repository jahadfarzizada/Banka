package com.example.banka.presentation.ui.format

import androidx.compose.runtime.Composable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.ui.res.stringResource
import com.example.banka.R

private const val MONTHS_IN_YEAR = 12

@Composable
@ReadOnlyComposable
fun monthsDuration(months: Int): String {
    val years = months / MONTHS_IN_YEAR
    val rest = months % MONTHS_IN_YEAR
    return listOfNotNull(
        stringResource(R.string.duration_years, years).takeIf { years > 0 },
        stringResource(R.string.duration_months, rest).takeIf { rest > 0 || years == 0 }
    ).joinToString(" ")
}