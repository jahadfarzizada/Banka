package com.example.banka.domain.repository

import com.example.banka.domain.model.Saving
import com.example.banka.domain.model.SavingEntry
import com.example.banka.domain.model.SavingGoal
import kotlinx.coroutines.flow.Flow

interface SavingRepository {
    fun observeAll(workspaceId: Long): Flow<List<Saving>>
    fun observeById(id: Long): Flow<Saving?>
    suspend fun getById(id: Long): SavingGoal?
    suspend fun add(goal: SavingGoal): Long
    suspend fun update(goal: SavingGoal)
    suspend fun delete(id: Long)
    suspend fun addEntry(entry: SavingEntry): Long
    suspend fun deleteEntry(id: Long)
}