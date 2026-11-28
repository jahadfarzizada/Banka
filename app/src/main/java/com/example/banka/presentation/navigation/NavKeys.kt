package com.example.banka.presentation.navigation

import androidx.navigation3.runtime.NavKey
import kotlinx.serialization.Serializable

sealed interface BankaRoutes : NavKey {

    @Serializable
    data object Home : BankaRoutes

    @Serializable
    data object Incomes : BankaRoutes

    @Serializable
    data object Expenses : BankaRoutes

    @Serializable
    data object Savings : BankaRoutes

    @Serializable
    data object Settings : BankaRoutes

    @Serializable
    data object NewExpense : BankaRoutes

    @Serializable
    data class EditExpense(val expenseId: Long) : BankaRoutes

    @Serializable
    data class ExpenseDetail(val expenseId: Long) : BankaRoutes

    @Serializable
    data object NewIncome : BankaRoutes

    @Serializable
    data class EditIncome(val incomeId: Long) : BankaRoutes

    @Serializable
    data object NewSaving : BankaRoutes

    @Serializable
    data class EditSaving(val savingId: Long) : BankaRoutes

    @Serializable
    data class SavingDetail(val savingId: Long) : BankaRoutes
}

