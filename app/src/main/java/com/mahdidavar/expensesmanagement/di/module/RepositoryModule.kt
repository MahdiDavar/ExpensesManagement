package com.mahdidavar.expensesmanagement.di.module

import com.mahdidavar.expensesmanagement.data.repository.BudgetRepositoryImpl
import com.mahdidavar.expensesmanagement.data.repository.InvoicesRepositoryImpl
import com.mahdidavar.expensesmanagement.data.repository.LoginRepositoryImpl
import com.mahdidavar.expensesmanagement.data.repository.SettingRepositoryImpl
import com.mahdidavar.expensesmanagement.data.repository.SplashRepositoryImpl
import com.mahdidavar.expensesmanagement.data.repository.UserRepositoryImpl
import com.mahdidavar.expensesmanagement.domain.repository.BudgetRepository
import com.mahdidavar.expensesmanagement.domain.repository.InvoiceRepository
import com.mahdidavar.expensesmanagement.domain.repository.LoginRepository
import com.mahdidavar.expensesmanagement.domain.repository.SettingRepository
import com.mahdidavar.expensesmanagement.domain.repository.SplashRepository
import com.mahdidavar.expensesmanagement.domain.repository.UserRepository
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent

@Module
@InstallIn(SingletonComponent::class)
abstract class RepositoryModule {
    @Binds
    abstract fun bindBudgetRepository(
        impl: BudgetRepositoryImpl
    ): BudgetRepository

    @Binds
    abstract fun bindInvoiceRepository(
        impl: InvoicesRepositoryImpl
    ): InvoiceRepository

    @Binds
    abstract fun bindUserRepository(
        impl: UserRepositoryImpl
    ): UserRepository

    @Binds
    abstract fun bindLoginRepository(
        impl: LoginRepositoryImpl
    ): LoginRepository

    @Binds
    abstract fun bindSettingRepository(
        impl: SettingRepositoryImpl
    ): SettingRepository

    @Binds
    abstract fun bindSplashRepository(
        impl: SplashRepositoryImpl
    ): SplashRepository
}