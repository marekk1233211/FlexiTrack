package com.example.flexitrack.di

import com.example.flexitrack.data.repository.DataBackupRepositoryImpl
import com.example.flexitrack.data.repository.GoalEntryRepositoryImpl
import com.example.flexitrack.data.repository.GoalRepositoryImpl
import com.example.flexitrack.data.repository.SettingsRepositoryImpl
import com.example.flexitrack.data.repository.StatsRepositoryImpl
import com.example.flexitrack.domain.repository.DataBackupRepository
import com.example.flexitrack.domain.repository.GoalEntryRepository
import com.example.flexitrack.domain.repository.GoalRepository
import com.example.flexitrack.domain.repository.SettingsRepository
import com.example.flexitrack.domain.repository.StatsRepository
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
    abstract fun bindGoalRepository(impl: GoalRepositoryImpl): GoalRepository

    @Binds
    @Singleton
    abstract fun bindGoalEntryRepository(impl: GoalEntryRepositoryImpl): GoalEntryRepository

    @Binds
    @Singleton
    abstract fun bindStatsRepository(impl: StatsRepositoryImpl): StatsRepository

    @Binds
    @Singleton
    abstract fun bindSettingsRepository(impl: SettingsRepositoryImpl): SettingsRepository

    @Binds
    @Singleton
    abstract fun bindDataBackupRepository(impl: DataBackupRepositoryImpl): DataBackupRepository
}
