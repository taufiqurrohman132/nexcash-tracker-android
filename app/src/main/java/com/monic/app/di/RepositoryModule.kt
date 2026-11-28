package com.monic.app.di

import com.monic.app.core.datasource.repository.BudgetRepositoryImpl
import com.monic.app.core.datasource.repository.CategoryRepositoryImpl
import com.monic.app.core.datasource.repository.PreferencesRepositoryImpl
import com.monic.app.core.datasource.repository.RecurringTransactionRepositoryImpl
import com.monic.app.core.datasource.repository.TransactionRepositoryImpl
import com.monic.app.core.domain.repository.BudgetRepository
import com.monic.app.core.domain.repository.CategoryRepository
import com.monic.app.core.domain.repository.PreferencesRepository
import com.monic.app.core.domain.repository.RecurringTransactionRepository
import com.monic.app.core.domain.repository.TransactionRepository
import com.monic.app.feature.account.data.AccountRepositoryImpl
import com.monic.app.feature.account.domain.repository.AccountRepository
import com.monic.app.feature.notification.data.NotificationHistoryRepositoryImpl
import com.monic.app.feature.notification.data.NotificationPreferenceRepositoryImpl
import com.monic.app.feature.notification.domain.repository.NotificationHistoryRepository
import com.monic.app.feature.notification.domain.repository.NotificationPreferenceRepository
import com.monic.app.feature.settings.data.SettingsRepositoryImpl
import com.monic.app.feature.settings.domain.repository.SettingsRepository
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
    abstract fun bindCategoryRepository(
        impl: CategoryRepositoryImpl,
    ): CategoryRepository

    @Binds
    @Singleton
    abstract fun bindTrasactionsRepository(
        impl: TransactionRepositoryImpl,
    ): TransactionRepository

    @Binds
    @Singleton
    abstract fun bindBudgetRepository(
        impl: BudgetRepositoryImpl,
    ): BudgetRepository

    @Binds
    @Singleton
    abstract fun bindAccountRepository(
        impl: AccountRepositoryImpl,
    ): AccountRepository

    @Binds
    @Singleton
    abstract fun bindPreferencesRepository(
        impl: PreferencesRepositoryImpl,
    ): PreferencesRepository

    @Binds
    @Singleton
    abstract fun bindSettingsRepository(
        impl: SettingsRepositoryImpl,
    ): SettingsRepository

    @Binds
    @Singleton
    abstract fun bindNotificationPreferenceRepository(
        impl: NotificationPreferenceRepositoryImpl,
    ): NotificationPreferenceRepository

    @Binds
    @Singleton
    abstract fun bindNotificationHistoryRepository(
        impl: NotificationHistoryRepositoryImpl,
    ): NotificationHistoryRepository

    @Binds
    @Singleton
    abstract fun bindRecurringTransactionRepository(
        impl: RecurringTransactionRepositoryImpl,
    ): RecurringTransactionRepository

}