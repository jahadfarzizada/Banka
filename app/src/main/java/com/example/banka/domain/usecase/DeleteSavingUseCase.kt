package com.example.banka.domain.usecase

import com.example.banka.domain.repository.SavingRepository
import javax.inject.Inject

class DeleteSavingUseCase @Inject constructor(
    private val repository: SavingRepository
) {
    suspend operator fun invoke(savingId: Long) = repository.delete(savingId)
}