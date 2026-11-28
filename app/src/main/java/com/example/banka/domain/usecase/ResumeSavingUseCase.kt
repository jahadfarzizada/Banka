package com.example.banka.domain.usecase

import com.example.banka.domain.repository.SavingRepository
import java.time.YearMonth
import javax.inject.Inject

class ResumeSavingUseCase @Inject constructor(
    private val repository: SavingRepository,
    private val setMonthSkipped: SetSavingMonthSkippedUseCase
) {
    suspend operator fun invoke(savingId: Long, currentMonth: YearMonth) {
        val goal = repository.getById(savingId) ?: return
        val pausedFrom = goal.pausedFrom ?: return

        var month = maxOf(pausedFrom, goal.startMonth)
        while (month < currentMonth) {
            setMonthSkipped(savingId, month, skipped = true)
            month = month.plusMonths(1)
        }
        repository.update(goal.copy(pausedFrom = null))
    }
}