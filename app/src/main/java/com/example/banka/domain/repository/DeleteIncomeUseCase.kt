package com.example.banka.domain.usecase

import com.example.banka.domain.repository.IncomeRepository
import javax.inject.Inject

class DeleteIncomeUseCase @Inject constructor(
    private val repository: IncomeRepository
) {
    suspend operator fun invoke(incomeId: Long) = repository.delete(incomeId)
}