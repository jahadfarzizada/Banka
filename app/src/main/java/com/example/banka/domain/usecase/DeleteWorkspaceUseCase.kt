package com.example.banka.domain.usecase

import com.example.banka.domain.repository.WorkspaceRepository
import javax.inject.Inject
import kotlinx.coroutines.flow.first

class DeleteWorkspaceUseCase @Inject constructor(
    private val repository: WorkspaceRepository
) {
    suspend operator fun invoke(workspaceId: Long): Boolean {
        val workspaces = repository.observeAll().first()
        val target = workspaces.firstOrNull { it.id == workspaceId } ?: return false
        val successor = workspaces.firstOrNull { it.id != workspaceId } ?: return false

        repository.delete(workspaceId)
        if (target.isDefault) repository.setDefault(successor.id)
        return true
    }
}