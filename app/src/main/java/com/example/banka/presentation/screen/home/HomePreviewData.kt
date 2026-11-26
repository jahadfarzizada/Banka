package com.example.banka.presentation.screen.home

import com.example.banka.R
import com.example.banka.core.ui.UiText
import com.example.banka.domain.model.BudgetSummary
import com.example.banka.domain.model.Money
import java.time.YearMonth

internal object HomePreviewData {

    private val month = YearMonth.of(2026, 11)

    val state = HomeState(
        workspaceName = "Home",
        month = month,
        summary = BudgetSummary(income = Money.ofMajor(1800), expenses = Money.ofMajor(740)),
        expenses = listOf(
            HomeExpenseItem(
                id = 1,
                title = UiText.Dynamic("Qaz və elektrik"),
                iconRes = R.drawable.ic_local_fire_department,
                date = month.atDay(18),
                category = HomeExpenseCategory(UiText.Dynamic("Kommunal"), R.drawable.ic_bolt),
                attributes = listOf(UiText.Dynamic("Aylıq"), UiText.Dynamic("Dəyişən")),
                amount = Money.ofMajor(150)
            ),
            HomeExpenseItem(
                id = 2,
                title = UiText.Dynamic("İş lotereyası"),
                iconRes = R.drawable.ic_confirmation_number,
                date = month.atDay(15),
                category = HomeExpenseCategory(UiText.Dynamic("Digər"), R.drawable.ic_category),
                attributes = listOf(UiText.Dynamic("Birdəfəlik"), UiText.Dynamic("Sabit")),
                amount = Money.ofMajor(240)
            ),
            HomeExpenseItem(
                id = 3,
                title = UiText.Dynamic("İpoteka krediti"),
                iconRes = R.drawable.ic_account_balance,
                date = month.atDay(12),
                category = HomeExpenseCategory(UiText.Dynamic("Kredit"), R.drawable.ic_credit_card),
                attributes = listOf(
                    UiText.Dynamic("Aylıq"),
                    UiText.Dynamic("Sabit"),
                    UiText.Dynamic("Uzunmüddətli")
                ),
                amount = Money.ofMajor(350)
            )
        )
    )

    val emptyState = state.copy(summary = BudgetSummary(), expenses = emptyList())
}