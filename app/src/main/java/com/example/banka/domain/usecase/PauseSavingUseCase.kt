package com.example.banka.domain.usecase

import com.example.banka.domain.repository.SavingRepository
import java.time.YearMonth
import javax.inject.Inject

class PauseSavingUseCase @Inject constructor(
    private val repository: SavingRepository
) {
    suspend operator fun invoke(savingId: Long, from: YearMonth) {
        val goal = repository.getById(savingId) ?: return
        if (goal.pausedFrom == null) repository.update(goal.copy(pausedFrom = from))
    }
}