package com.example.banka.presentation.navigation

import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import com.example.banka.R

enum class TopLevelDestination(
    val route: BankaRoutes,
    @StringRes val labelRes: Int,
    @DrawableRes val iconRes: Int
) {
    Home(BankaRoutes.Home, R.string.nav_home, R.drawable.ic_home),
    Expenses(BankaRoutes.Expenses, R.string.nav_expenses, R.drawable.ic_receipt_long),
    Savings(BankaRoutes.Savings, R.string.nav_savings, R.drawable.ic_savings),
    Settings(BankaRoutes.Settings, R.string.nav_settings, R.drawable.ic_settings)
}