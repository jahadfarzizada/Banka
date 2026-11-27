package com.example.banka.domain.usecase

import com.example.banka.domain.model.Workspace
import com.example.banka.domain.repository.WorkspaceRepository
import javax.inject.Inject
import kotlinx.coroutines.flow.Flow

class ObserveCurrentWorkspaceUseCase @Inject constructor(
    private val repository: WorkspaceRepository
) {
    operator fun invoke(): Flow<Workspace> = repository.observeCurrent()
}