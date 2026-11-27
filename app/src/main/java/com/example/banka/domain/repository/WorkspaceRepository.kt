package com.example.banka.domain.repository

import com.example.banka.domain.model.Workspace
import kotlinx.coroutines.flow.Flow

interface WorkspaceRepository {
    fun observeCurrent(): Flow<Workspace>
    fun observeById(id: Long): Flow<Workspace?>
}