package com.example.banka.domain.usecase

import com.example.banka.domain.model.SavingGoal
import com.example.banka.domain.repository.SavingRepository
import javax.inject.Inject

class UpdateSavingUseCase @Inject constructor(
    private val repository: SavingRepository
) {
    suspend operator fun invoke(goal: SavingGoal) = repository.update(goal)
}