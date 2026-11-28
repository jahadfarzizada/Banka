package com.example.banka.domain.usecase

import com.example.banka.di.DefaultDispatcher
import com.example.banka.domain.budget.BudgetCalculator
import com.example.banka.domain.model.ExpenseOccurrence
import com.example.banka.domain.model.MonthlyBudget
import com.example.banka.domain.repository.ExpenseRepository
import com.example.banka.domain.repository.IncomeRepository
import com.example.banka.domain.repository.SavingRepository
import com.example.banka.domain.repository.WorkspaceRepository
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOn
import java.time.YearMonth
import javax.inject.Inject

class ObserveMonthlyBudgetUseCase @Inject constructor(
    private val workspaceRepository: WorkspaceRepository,
    private val expenseRepository: ExpenseRepository,
    private val incomeRepository: IncomeRepository,
    private val savingRepository: SavingRepository,
    private val calculator: BudgetCalculator,
    @param:DefaultDispatcher private val dispatcher: CoroutineDispatcher
) {
    @OptIn(ExperimentalCoroutinesApi::class)
    operator fun invoke(month: YearMonth): Flow<MonthlyBudget> =
        workspaceRepository.observeCurrent()
            .flatMapLatest { workspace ->
                combine(
                    expenseRepository.observeAll(workspace.id),
                    incomeRepository.observeAll(workspace.id),
                    savingRepository.observeAll(workspace.id)
                ) { expenses, incomes, savings ->
                    MonthlyBudget(
                        workspace = workspace,
                        month = month,
                        summary = calculator.summaryFor(month, incomes, expenses, savings),
                        expenses = expenses
                            .mapNotNull { expense ->
                                expense.schedule.dateIn(month)?.let { ExpenseOccurrence(expense, it) }
                            }
                            .sortedWith(
                                compareByDescending<ExpenseOccurrence> { it.date }
                                    .thenByDescending { it.expense.id }
                            )
                    )
                }
            }
            .flowOn(dispatcher)
}