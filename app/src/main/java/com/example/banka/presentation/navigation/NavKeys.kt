package com.example.banka.presentation.navigation

import androidx.navigation3.runtime.NavKey
import kotlinx.serialization.Serializable

sealed interface BankaRoutes : NavKey {

    @Serializable
    data object Home : BankaRoutes

    @Serializable
    data object NewExpense : BankaRoutes

    @Serializable
    data class ExpenseDetail(val expenseId: Long) : BankaRoutes
}