package com.example.banka.domain.usecase

import com.example.banka.domain.model.Expense
import com.example.banka.domain.repository.ExpenseRepository
import javax.inject.Inject

class GetExpenseUseCase @Inject constructor(
    private val repository: ExpenseRepository
) {
    suspend operator fun invoke(expenseId: Long): Expense? = repository.getById(expenseId)
}
