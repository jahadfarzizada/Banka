package com.example.banka.domain.repository

import com.example.banka.domain.model.Income
import kotlinx.coroutines.flow.Flow

interface IncomeRepository {
    fun observeAll(workspaceId: Long): Flow<List<Income>>
    suspend fun getById(id: Long): Income?
    suspend fun add(income: Income): Long
    suspend fun update(income: Income)
    suspend fun delete(id: Long)
}
