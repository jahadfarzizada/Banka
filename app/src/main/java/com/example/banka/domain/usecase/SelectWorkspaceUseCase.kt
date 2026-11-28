package com.example.banka.domain.usecase

import com.example.banka.domain.repository.WorkspaceRepository
import javax.inject.Inject

class SelectWorkspaceUseCase @Inject constructor(
    private val repository: WorkspaceRepository
) {
    operator fun invoke(workspaceId: Long) = repository.select(workspaceId)
}