package com.example.banka.data.repository

import com.example.banka.data.local.dao.WorkspaceDao
import com.example.banka.data.local.entity.WorkspaceEntity
import com.example.banka.data.mapper.toDomain
import com.example.banka.domain.model.Workspace
import com.example.banka.domain.repository.WorkspaceRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.onEach
import javax.inject.Inject

class OfflineWorkspaceRepository @Inject constructor(
    private val dao: WorkspaceDao
) : WorkspaceRepository {

    override fun observeCurrent(): Flow<Workspace> =
        dao.observeFirst()
            .onEach { if (it == null) dao.insert(WorkspaceEntity(name = DEFAULT_WORKSPACE)) }
            .filterNotNull()
            .map { it.toDomain() }

    private companion object {
        const val DEFAULT_WORKSPACE = "Home"
    }

    override fun observeById(id: Long): Flow<Workspace?> =
        dao.observeById(id).map { it?.toDomain() }
}