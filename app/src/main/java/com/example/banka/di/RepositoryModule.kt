package com.example.banka.di

import com.example.banka.data.repository.OfflineExpenseRepository
import com.example.banka.data.repository.OfflineIncomeRepository
import com.example.banka.data.repository.OfflineSavingRepository
import com.example.banka.data.repository.OfflineWorkspaceRepository
import com.example.banka.domain.repository.ExpenseRepository
import com.example.banka.domain.repository.IncomeRepository
import com.example.banka.domain.repository.SavingRepository
import com.example.banka.domain.repository.WorkspaceRepository
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class RepositoryModule {

    @Binds
    @Singleton
    abstract fun bindWorkspaceRepository(impl: OfflineWorkspaceRepository): WorkspaceRepository
    @Binds
    @Singleton
    abstract fun bindExpenseRepository(impl: OfflineExpenseRepository): ExpenseRepository
    @Binds
    @Singleton
    abstract fun bindIncomeRepository(impl: OfflineIncomeRepository): IncomeRepository
    @Binds
    @Singleton
    abstract fun bindSavingRepository(impl: OfflineSavingRepository): SavingRepository
}