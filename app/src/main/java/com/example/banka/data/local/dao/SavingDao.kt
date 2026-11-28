package com.example.banka.data.local.dao

import androidx.room3.Dao
import androidx.room3.Insert
import androidx.room3.Query
import androidx.room3.Update
import com.example.banka.data.local.entity.SavingEntity
import com.example.banka.data.local.entity.SavingEntryEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface SavingDao {

    @Query("SELECT * FROM savings WHERE workspace_id = :workspaceId")
    fun observeByWorkspace(workspaceId: Long): Flow<List<SavingEntity>>

    @Query(
        """
        SELECT saving_entries.* FROM saving_entries
        INNER JOIN savings ON savings.id = saving_entries.saving_id
        WHERE savings.workspace_id = :workspaceId
        """
    )
    fun observeEntriesByWorkspace(workspaceId: Long): Flow<List<SavingEntryEntity>>

    @Query("SELECT * FROM savings WHERE id = :id")
    fun observeById(id: Long): Flow<SavingEntity?>

    @Query("SELECT * FROM saving_entries WHERE saving_id = :savingId")
    fun observeEntries(savingId: Long): Flow<List<SavingEntryEntity>>

    @Query("SELECT * FROM savings WHERE id = :id")
    suspend fun getById(id: Long): SavingEntity?

    @Insert
    suspend fun insert(saving: SavingEntity): Long

    @Update
    suspend fun update(saving: SavingEntity)

    @Query("DELETE FROM savings WHERE id = :id")
    suspend fun deleteById(id: Long)

    @Insert
    suspend fun insertEntry(entry: SavingEntryEntity): Long

    @Query("DELETE FROM saving_entries WHERE id = :id")
    suspend fun deleteEntryById(id: Long)
}