package com.example.banka.data.local.entity

import androidx.room3.ColumnInfo
import androidx.room3.Entity
import androidx.room3.ForeignKey
import androidx.room3.Index
import androidx.room3.PrimaryKey
import com.example.banka.domain.model.SavingEntryType

@Entity(
    tableName = "saving_entries",
    foreignKeys = [
        ForeignKey(
            entity = SavingEntity::class,
            parentColumns = ["id"],
            childColumns = ["saving_id"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index("saving_id")]
)
data class SavingEntryEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    @ColumnInfo(name = "saving_id") val savingId: Long,
    val type: SavingEntryType,
    @ColumnInfo(name = "epoch_day") val epochDay: Long,
    @ColumnInfo(name = "amount_minor") val amountMinor: Long,
    val note: String
)