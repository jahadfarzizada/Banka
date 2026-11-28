package com.example.banka.domain.usecase

import com.example.banka.di.DefaultDispatcher
import com.example.banka.domain.budget.SavingPlanner
import com.example.banka.domain.model.SavingProgress
import com.example.banka.domain.repository.SavingRepository
import java.time.YearMonth
import javax.inject.Inject
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.map

class ObserveSavingProgressUseCase @Inject constructor(
    private val repository: SavingRepository,
    private val planner: SavingPlanner,
    @param:DefaultDispatcher private val dispatcher: CoroutineDispatcher
) {
    operator fun invoke(savingId: Long, asOf: YearMonth): Flow<SavingProgress?> =
        repository.observeById(savingId)
            .map { saving -> saving?.let { planner.progress(it, asOf) } }
            .flowOn(dispatcher)
}