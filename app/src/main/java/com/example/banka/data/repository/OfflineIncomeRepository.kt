package com.example.banka.data.repository

import com.example.banka.data.local.dao.IncomeDao
import com.example.banka.data.mapper.toDomain
import com.example.banka.data.mapper.toEntity
import com.example.banka.domain.model.Income
import com.example.banka.domain.repository.IncomeRepository
import javax.inject.Inject
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class OfflineIncomeRepository @Inject constructor(
    private val dao: IncomeDao
) : IncomeRepository {

    override fun observeAll(workspaceId: Long): Flow<List<Income>> =
        dao.observeByWorkspace(workspaceId).map { list -> list.map { it.toDomain() } }

    override suspend fun getById(id: Long): Income? = dao.getById(id)?.toDomain()

    override suspend fun add(income: Income): Long = dao.insert(income.toEntity())

    override suspend fun update(income: Income) = dao.update(income.toEntity())

    override suspend fun delete(id: Long) = dao.deleteById(id)
}
