package com.example.banka.domain.repository

import com.example.banka.domain.model.Expense
import kotlinx.coroutines.flow.Flow

interface ExpenseRepository {
    fun observeAll(workspaceId: Long): Flow<List<Expense>>
    fun observeById(id: Long): Flow<Expense?>
    suspend fun getById(id: Long): Expense?
    suspend fun add(expense: Expense): Long
    suspend fun update(expense: Expense)
    suspend fun delete(id: Long)
}
