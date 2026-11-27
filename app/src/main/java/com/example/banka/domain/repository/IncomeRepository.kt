package com.example.banka.domain.repository

import com.example.banka.domain.model.Income
import kotlinx.coroutines.flow.Flow

interface IncomeRepository {
    fun observeAll(workspaceId: Long): Flow<List<Income>>
    suspend fun add(income: Income): Long
    suspend fun delete(id: Long)
}
