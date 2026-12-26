package io.github.omar0o.silah.core.di

import android.content.Context
import io.github.omar0o.silah.data.AppDatabase
import io.github.omar0o.silah.data.CommunicationLogDao
import io.github.omar0o.silah.data.FamilyMemoryDao
import io.github.omar0o.silah.data.QuickTemplateDao
import io.github.omar0o.silah.data.RelativeDao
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
    fun provideAppDatabase(
        @ApplicationContext context: Context
    ): AppDatabase {
        return AppDatabase.getDatabase(context)
    }

    @Provides
    fun provideRelativeDao(database: AppDatabase): RelativeDao {
        return database.relativeDao()
    }

    @Provides
    fun provideCommunicationLogDao(database: AppDatabase): CommunicationLogDao {
        return database.communicationLogDao()
    }

    @Provides
    fun provideQuickTemplateDao(database: AppDatabase): QuickTemplateDao {
        return database.quickTemplateDao()
    }

    @Provides
    fun provideFamilyMemoryDao(database: AppDatabase): FamilyMemoryDao {
        return database.familyMemoryDao()
    }
}
