package com.example.banka.data.local.dao

import androidx.room3.Dao
import androidx.room3.Insert
import androidx.room3.Query
import com.example.banka.data.local.entity.IncomeEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface IncomeDao {

    @Query("SELECT * FROM incomes WHERE workspace_id = :workspaceId")
    fun observeByWorkspace(workspaceId: Long): Flow<List<IncomeEntity>>

    @Insert
    suspend fun insert(income: IncomeEntity): Long

    @Query("DELETE FROM incomes WHERE id = :id")
    suspend fun deleteById(id: Long)
}