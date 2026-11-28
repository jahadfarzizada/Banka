package com.example.banka.domain.usecase

import com.example.banka.domain.model.SavingGoal
import com.example.banka.domain.repository.SavingRepository
import com.example.banka.domain.repository.WorkspaceRepository
import javax.inject.Inject
import kotlinx.coroutines.flow.first

class AddSavingUseCase @Inject constructor(
    private val workspaceRepository: WorkspaceRepository,
    private val savingRepository: SavingRepository
) {
    suspend operator fun invoke(goal: SavingGoal): Long {
        val workspace = workspaceRepository.observeCurrent().first()
        return savingRepository.add(goal.copy(id = 0, workspaceId = workspace.id))
    }
}