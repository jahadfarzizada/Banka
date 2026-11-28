package com.example.banka.data.local

import androidx.room3.AutoMigration
import androidx.room3.Database
import androidx.room3.RoomDatabase
import com.example.banka.data.local.dao.ExpenseDao
import com.example.banka.data.local.dao.IncomeDao
import com.example.banka.data.local.dao.SavingDao
import com.example.banka.data.local.dao.WorkspaceDao
import com.example.banka.data.local.entity.ExpenseEntity
import com.example.banka.data.local.entity.IncomeEntity
import com.example.banka.data.local.entity.WorkspaceEntity
import com.example.banka.data.local.migration.WorkspaceDefaultMigration
import com.example.banka.data.local.entity.SavingEntity
import com.example.banka.data.local.entity.SavingEntryEntity

@Database(
    entities = [
        WorkspaceEntity::class,
        ExpenseEntity::class,
        IncomeEntity::class,
        SavingEntity::class,
        SavingEntryEntity::class
    ],
    version = 4,
    autoMigrations = [
        AutoMigration(from = 1, to = 2),
        AutoMigration(from = 2, to = 3, spec = WorkspaceDefaultMigration::class),
        AutoMigration(from = 3, to = 4)
    ]
)
abstract class BankaDatabase : RoomDatabase() {
    abstract fun workspaceDao(): WorkspaceDao
    abstract fun expenseDao(): ExpenseDao
    abstract fun incomeDao(): IncomeDao
    abstract fun savingDao(): SavingDao
}