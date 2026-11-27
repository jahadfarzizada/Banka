package com.example.banka.data.repository

import com.example.banka.data.local.dao.ExpenseDao
import com.example.banka.data.mapper.toDomain
import com.example.banka.data.mapper.toEntity
import com.example.banka.domain.model.Expense
import com.example.banka.domain.repository.ExpenseRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject

class OfflineExpenseRepository @Inject constructor(
    private val dao: ExpenseDao
) : ExpenseRepository {

    override fun observeAll(workspaceId: Long): Flow<List<Expense>> =
        dao.observeByWorkspace(workspaceId).map { list -> list.map { it.toDomain() } }

    override suspend fun add(expense: Expense): Long = dao.insert(expense.toEntity())

    override fun observeById(id: Long): Flow<Expense?> =
        dao.observeById(id).map { it?.toDomain() }

    override suspend fun delete(id: Long) = dao.deleteById(id)
}