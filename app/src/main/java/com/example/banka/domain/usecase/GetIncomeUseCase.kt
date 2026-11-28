package com.example.banka.domain.usecase

import com.example.banka.domain.model.Income
import com.example.banka.domain.repository.IncomeRepository
import javax.inject.Inject

class GetIncomeUseCase @Inject constructor(
    private val repository: IncomeRepository
) {
    suspend operator fun invoke(incomeId: Long): Income? = repository.getById(incomeId)
}
