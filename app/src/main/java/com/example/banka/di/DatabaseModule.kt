package com.example.banka.di

import android.content.Context
import androidx.room3.Room
import androidx.sqlite.driver.bundled.BundledSQLiteDriver
import com.example.banka.data.local.BankaDatabase
import com.example.banka.data.local.dao.ExpenseDao
import com.example.banka.data.local.dao.IncomeDao
import com.example.banka.data.local.dao.SavingDao
import com.example.banka.data.local.dao.WorkspaceDao
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton
import kotlinx.coroutines.CoroutineDispatcher

@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {

    private const val DATABASE_NAME = "banka.db"

    @Provides
    @Singleton
    fun provideDatabase(
        @ApplicationContext context: Context,
        @IoDispatcher ioDispatcher: CoroutineDispatcher
    ): BankaDatabase =
        Room.databaseBuilder<BankaDatabase>(context, DATABASE_NAME)
            .setDriver(BundledSQLiteDriver())
            .setQueryCoroutineContext(ioDispatcher)
            .build()

    @Provides
    fun provideWorkspaceDao(db: BankaDatabase): WorkspaceDao = db.workspaceDao()
    @Provides
    fun provideExpenseDao(db: BankaDatabase): ExpenseDao = db.expenseDao()
    @Provides
    fun provideIncomeDao(db: BankaDatabase): IncomeDao = db.incomeDao()
    @Provides
    fun provideSavingDao(db: BankaDatabase): SavingDao = db.savingDao()
}