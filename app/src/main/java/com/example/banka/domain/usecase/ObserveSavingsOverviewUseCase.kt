package com.example.banka.domain.usecase

import com.example.banka.di.DefaultDispatcher
import com.example.banka.domain.budget.SavingPlanner
import com.example.banka.domain.model.SavingProgress
import com.example.banka.domain.model.SavingsOverview
import com.example.banka.domain.repository.SavingRepository
import com.example.banka.domain.repository.WorkspaceRepository
import java.time.YearMonth
import javax.inject.Inject
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.map

class ObserveSavingsOverviewUseCase @Inject constructor(
    private val workspaceRepository: WorkspaceRepository,
    private val savingRepository: SavingRepository,
    private val planner: SavingPlanner,
    @param:DefaultDispatcher private val dispatcher: CoroutineDispatcher
) {
    @OptIn(ExperimentalCoroutinesApi::class)
    operator fun invoke(asOf: YearMonth): Flow<SavingsOverview> =
        workspaceRepository.observeCurrent()
            .flatMapLatest { workspace -> savingRepository.observeAll(workspace.id) }
            .map { savings ->
                SavingsOverview(
                    savings
                        .map { planner.progress(it, asOf) }
                        .sortedWith(
                            compareByDescending<SavingProgress> { it.isActive }
                                .thenByDescending { it.goal.id }
                        )
                )
            }
            .flowOn(dispatcher)
}