package com.example.banka.data.local

import androidx.room3.AutoMigration
import androidx.room3.Database
import androidx.room3.RoomDatabase
import com.example.banka.data.local.dao.ExpenseDao
import com.example.banka.data.local.dao.IncomeDao
import com.example.banka.data.local.dao.WorkspaceDao
import com.example.banka.data.local.entity.ExpenseEntity
import com.example.banka.data.local.entity.IncomeEntity
import com.example.banka.data.local.entity.WorkspaceEntity

@Database(
    entities = [WorkspaceEntity::class, ExpenseEntity::class, IncomeEntity::class],
    version = 2,
    autoMigrations = [AutoMigration(from = 1, to = 2)]
)
abstract class BankaDatabase : RoomDatabase() {
    abstract fun workspaceDao(): WorkspaceDao
    abstract fun expenseDao(): ExpenseDao
    abstract fun incomeDao(): IncomeDao
}