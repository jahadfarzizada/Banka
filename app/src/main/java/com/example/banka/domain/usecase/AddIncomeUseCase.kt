package com.example.banka.domain.usecase

import com.example.banka.domain.model.Income
import com.example.banka.domain.repository.IncomeRepository
import com.example.banka.domain.repository.WorkspaceRepository
import javax.inject.Inject
import kotlinx.coroutines.flow.first

class AddIncomeUseCase @Inject constructor(
    private val workspaceRepository: WorkspaceRepository,
    private val incomeRepository: IncomeRepository
) {
    suspend operator fun invoke(income: Income): Long {
        val workspace = workspaceRepository.observeCurrent().first()
        return incomeRepository.add(income.copy(id = 0, workspaceId = workspace.id))
    }
}