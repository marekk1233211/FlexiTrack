package com.example.flexitrack.di

import android.content.Context
import androidx.room.Room
import com.example.flexitrack.data.local.FlexiTrackDatabase
import com.example.flexitrack.data.local.dao.GoalDao
import com.example.flexitrack.data.local.dao.GoalEntryDao
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {

    @Provides
    @Singleton
    fun provideFlexiTrackDatabase(
        @ApplicationContext context: Context,
    ): FlexiTrackDatabase =
        Room.databaseBuilder(
            context,
            FlexiTrackDatabase::class.java,
            FlexiTrackDatabase.DATABASE_NAME,
        ).build()

    @Provides
    fun provideGoalDao(database: FlexiTrackDatabase): GoalDao =
        database.goalDao()

    @Provides
    fun provideGoalEntryDao(database: FlexiTrackDatabase): GoalEntryDao =
        database.goalEntryDao()
}
