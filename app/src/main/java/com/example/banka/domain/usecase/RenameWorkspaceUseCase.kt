package com.example.banka.domain.usecase

import com.example.banka.domain.repository.WorkspaceRepository
import javax.inject.Inject

class RenameWorkspaceUseCase @Inject constructor(
    private val repository: WorkspaceRepository
) {
    suspend operator fun invoke(workspaceId: Long, name: String) =
        repository.rename(workspaceId, name.trim())
}