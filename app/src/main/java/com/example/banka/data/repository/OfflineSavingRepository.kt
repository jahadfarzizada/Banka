package com.example.banka.data.repository

import com.example.banka.data.local.dao.SavingDao
import com.example.banka.data.mapper.toDomain
import com.example.banka.data.mapper.toEntity
import com.example.banka.domain.model.Saving
import com.example.banka.domain.model.SavingEntry
import com.example.banka.domain.model.SavingGoal
import com.example.banka.domain.repository.SavingRepository
import javax.inject.Inject
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine

class OfflineSavingRepository @Inject constructor(
    private val dao: SavingDao
) : SavingRepository {

    override fun observeAll(workspaceId: Long): Flow<List<Saving>> =
        combine(
            dao.observeByWorkspace(workspaceId),
            dao.observeEntriesByWorkspace(workspaceId)
        ) { savings, entries ->
            val entriesBySaving = entries.groupBy { it.savingId }
            savings.map { saving ->
                Saving(
                    goal = saving.toDomain(),
                    entries = entriesBySaving[saving.id].orEmpty().map { it.toDomain() }
                )
            }
        }

    override fun observeById(id: Long): Flow<Saving?> =
        combine(dao.observeById(id), dao.observeEntries(id)) { saving, entries ->
            saving?.let { Saving(goal = it.toDomain(), entries = entries.map { entry -> entry.toDomain() }) }
        }

    override suspend fun getById(id: Long): SavingGoal? = dao.getById(id)?.toDomain()

    override suspend fun add(goal: SavingGoal): Long = dao.insert(goal.toEntity())

    override suspend fun update(goal: SavingGoal) = dao.update(goal.toEntity())

    override suspend fun delete(id: Long) = dao.deleteById(id)

    override suspend fun addEntry(entry: SavingEntry): Long = dao.insertEntry(entry.toEntity())

    override suspend fun deleteEntry(id: Long) = dao.deleteEntryById(id)
}