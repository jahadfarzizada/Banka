package com.example.banka.domain.usecase

import com.example.banka.domain.budget.SavingPlanner
import com.example.banka.domain.model.Money
import com.example.banka.domain.repository.SavingRepository
import java.time.LocalDate
import java.time.YearMonth
import javax.inject.Inject
import kotlinx.coroutines.flow.first

class CompleteSavingUseCase @Inject constructor(
    private val repository: SavingRepository,
    private val planner: SavingPlanner,
    private val addDeposit: AddSavingDepositUseCase
) {
    suspend operator fun invoke(savingId: Long, date: LocalDate) {
        val saving = repository.observeById(savingId).first() ?: return
        val remaining = planner.progress(saving, YearMonth.from(date)).remaining
        if (remaining > Money.Zero) addDeposit(savingId, remaining, date, note = "")
    }
}