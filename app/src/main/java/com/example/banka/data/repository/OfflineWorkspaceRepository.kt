package com.example.banka.data.repository

import androidx.compose.ui.graphics.Path.Companion.combine
import com.example.banka.data.local.dao.WorkspaceDao
import com.example.banka.data.local.entity.WorkspaceEntity
import com.example.banka.data.mapper.toDomain
import com.example.banka.domain.model.Workspace
import com.example.banka.domain.repository.WorkspaceRepository
import javax.inject.Inject
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

class OfflineWorkspaceRepository @Inject constructor(
    private val dao: WorkspaceDao
) : WorkspaceRepository {

    private val selectedId = MutableStateFlow<Long?>(null)
    private val seedMutex = Mutex()

    override fun observeCurrent(): Flow<Workspace> =
        combine(dao.observeAll(), selectedId) { workspaces, selected ->
            workspaces.firstOrNull { it.id == selected } ?: workspaces.firstOrNull()
        }
            .onEach { if (it == null) seedDefault() }
            .filterNotNull()
            .map { it.toDomain() }
            .distinctUntilChanged()

    override fun observeAll(): Flow<List<Workspace>> =
        dao.observeAll().map { list -> list.map { it.toDomain() } }

    override fun observeById(id: Long): Flow<Workspace?> =
        dao.observeById(id).map { it?.toDomain() }

    override fun select(id: Long) {
        selectedId.value = id
    }

    override suspend fun add(name: String): Long = dao.insert(WorkspaceEntity(name = name))

    override suspend fun rename(id: Long, name: String) = dao.rename(id, name)

    override suspend fun setDefault(id: Long) = dao.setDefault(id)

    override suspend fun delete(id: Long) = dao.deleteById(id)

    private suspend fun seedDefault() = seedMutex.withLock {
        if (dao.count() == 0) dao.insert(WorkspaceEntity(name = DEFAULT_WORKSPACE, isDefault = true))
    }

    private companion object {
        const val DEFAULT_WORKSPACE = "Home"
    }
}