package com.example.banka.domain.repository

import com.example.banka.domain.model.Workspace
import kotlinx.coroutines.flow.Flow

interface WorkspaceRepository {
    fun observeCurrent(): Flow<Workspace>
    fun observeAll(): Flow<List<Workspace>>
    fun observeById(id: Long): Flow<Workspace?>
    fun select(id: Long)
    suspend fun add(name: String): Long
    suspend fun rename(id: Long, name: String)
    suspend fun setDefault(id: Long)
    suspend fun delete(id: Long)
}