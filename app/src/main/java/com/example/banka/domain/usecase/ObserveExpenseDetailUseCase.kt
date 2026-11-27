package com.example.banka.domain.usecase

import com.example.banka.domain.model.ExpenseDetail
import com.example.banka.domain.repository.ExpenseRepository
import com.example.banka.domain.repository.WorkspaceRepository
import javax.inject.Inject
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map

class ObserveExpenseDetailUseCase @Inject constructor(
    private val expenseRepository: ExpenseRepository,
    private val workspaceRepository: WorkspaceRepository
) {
    @OptIn(ExperimentalCoroutinesApi::class)
    operator fun invoke(expenseId: Long): Flow<ExpenseDetail?> =
        expenseRepository.observeById(expenseId).flatMapLatest { expense ->
            if (expense == null) {
                flowOf(null)
            } else {
                workspaceRepository.observeById(expense.workspaceId).map { workspace ->
                    ExpenseDetail(expense = expense, workspaceName = workspace?.name.orEmpty())
                }
            }
        }
}