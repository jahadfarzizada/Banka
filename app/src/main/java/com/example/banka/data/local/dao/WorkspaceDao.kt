package com.example.banka.data.local.dao

import androidx.room3.Dao
import androidx.room3.Insert
import androidx.room3.Query
import com.example.banka.data.local.entity.WorkspaceEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface WorkspaceDao {

    @Query("SELECT * FROM workspaces ORDER BY id LIMIT 1")
    fun observeFirst(): Flow<WorkspaceEntity?>

    @Insert
    suspend fun insert(workspace: WorkspaceEntity): Long

    @Query("SELECT * FROM workspaces WHERE id = :id")
    fun observeById(id: Long): Flow<WorkspaceEntity?>
}