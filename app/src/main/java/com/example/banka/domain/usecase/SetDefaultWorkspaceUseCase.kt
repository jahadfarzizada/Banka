package com.example.banka.domain.usecase

import com.example.banka.domain.repository.WorkspaceRepository
import javax.inject.Inject

class SetDefaultWorkspaceUseCase @Inject constructor(
    private val repository: WorkspaceRepository
) {
    suspend operator fun invoke(workspaceId: Long) = repository.setDefault(workspaceId)
}