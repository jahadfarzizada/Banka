package com.example.banka.data.local.entity

import androidx.room3.ColumnInfo
import androidx.room3.Entity
import androidx.room3.ForeignKey
import androidx.room3.Index
import androidx.room3.PrimaryKey
import com.example.banka.domain.model.IncomeCategory

@Entity(
    tableName = "incomes",
    foreignKeys = [
        ForeignKey(
            entity = WorkspaceEntity::class,
            parentColumns = ["id"],
            childColumns = ["workspace_id"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index("workspace_id")]
)
data class IncomeEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    @ColumnInfo(name = "workspace_id") val workspaceId: Long,
    @ColumnInfo(name = "source") val title: String,
    @ColumnInfo(defaultValue = "OTHER") val category: IncomeCategory,
    @ColumnInfo(name = "amount_minor") val amountMinor: Long,
    @ColumnInfo(name = "schedule_type", defaultValue = "MONTHLY") val scheduleType: ScheduleType,
    @ColumnInfo(name = "start_epoch_day") val startEpochDay: Long,
    @ColumnInfo(name = "payment_day") val paymentDay: Int?,
    @ColumnInfo(name = "end_epoch_day") val endEpochDay: Long?
)