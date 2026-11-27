package com.example.banka.domain.usecase

import com.example.banka.domain.model.Expense
import com.example.banka.domain.repository.ExpenseRepository
import com.example.banka.domain.repository.WorkspaceRepository
import javax.inject.Inject
import kotlinx.coroutines.flow.first

class AddExpenseUseCase @Inject constructor(
    private val workspaceRepository: WorkspaceRepository,
    private val expenseRepository: ExpenseRepository
) {
    suspend operator fun invoke(expense: Expense): Long {
        val workspace = workspaceRepository.observeCurrent().first()
        return expenseRepository.add(expense.copy(id = 0, workspaceId = workspace.id))
    }
}