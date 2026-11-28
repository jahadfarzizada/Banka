package com.example.banka.data.local.dao

import androidx.room3.Dao
import androidx.room3.Insert
import androidx.room3.Query
import com.example.banka.data.local.entity.WorkspaceEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface WorkspaceDao {

    @Query("SELECT * FROM workspaces ORDER BY is_default DESC, id")
    fun observeAll(): Flow<List<WorkspaceEntity>>

    @Query("SELECT * FROM workspaces WHERE id = :id")
    fun observeById(id: Long): Flow<WorkspaceEntity?>

    @Query("SELECT * FROM workspaces ORDER BY is_default DESC, id LIMIT 1")
    suspend fun getDefault(): WorkspaceEntity?

    @Query("SELECT COUNT(*) FROM workspaces")
    suspend fun count(): Int

    @Insert
    suspend fun insert(workspace: WorkspaceEntity): Long

    @Query("UPDATE workspaces SET name = :name WHERE id = :id")
    suspend fun rename(id: Long, name: String)

    @Query("UPDATE workspaces SET is_default = (id = :id)")
    suspend fun setDefault(id: Long)

    @Query("DELETE FROM workspaces WHERE id = :id")
    suspend fun deleteById(id: Long)
}