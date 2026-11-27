package com.example.banka.domain.usecase

import com.example.banka.domain.model.Income
import com.example.banka.domain.repository.IncomeRepository
import com.example.banka.domain.repository.WorkspaceRepository
import javax.inject.Inject
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.map

class ObserveIncomesUseCase @Inject constructor(
    private val workspaceRepository: WorkspaceRepository,
    private val incomeRepository: IncomeRepository
) {
    @OptIn(ExperimentalCoroutinesApi::class)
    operator fun invoke(): Flow<List<Income>> =
        workspaceRepository.observeCurrent()
            .flatMapLatest { incomeRepository.observeAll(it.id) }
            .map { incomes -> incomes.sortedByDescending { it.schedule.firstDate } }
}