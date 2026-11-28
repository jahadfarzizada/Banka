package com.example.banka.domain.usecase

import com.example.banka.domain.repository.WorkspaceRepository
import javax.inject.Inject

class AddWorkspaceUseCase @Inject constructor(
    private val repository: WorkspaceRepository
) {
    suspend operator fun invoke(name: String, makeDefault: Boolean): Long {
        val id = repository.add(name.trim())
        if (makeDefault) repository.setDefault(id)
        return id
    }
}