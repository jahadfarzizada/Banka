package com.example.banka.domain.usecase

import com.example.banka.domain.model.SavingGoal
import com.example.banka.domain.repository.SavingRepository
import javax.inject.Inject

class GetSavingUseCase @Inject constructor(
    private val repository: SavingRepository
) {
    suspend operator fun invoke(savingId: Long): SavingGoal? = repository.getById(savingId)
}