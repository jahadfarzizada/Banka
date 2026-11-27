package com.example.banka.domain.usecase

import com.example.banka.domain.repository.ExpenseRepository
import javax.inject.Inject

class DeleteExpenseUseCase @Inject constructor(
    private val repository: ExpenseRepository
) {
    suspend operator fun invoke(expenseId: Long) = repository.delete(expenseId)
}