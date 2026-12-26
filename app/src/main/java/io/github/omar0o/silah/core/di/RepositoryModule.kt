package io.github.omar0o.silah.core.di

import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import io.github.omar0o.silah.data.AppDatabase
import io.github.omar0o.silah.data.CommunicationLogDao
import io.github.omar0o.silah.data.FamilyMemoryDao
import io.github.omar0o.silah.data.QuickTemplateDao
import io.github.omar0o.silah.data.RelativeDao
import io.github.omar0o.silah.data.RelativeRepository
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object RepositoryModule {

    @Provides
    @Singleton
    fun provideRelativeRepository(
        database: AppDatabase,
        relativeDao: RelativeDao,
        communicationLogDao: CommunicationLogDao,
        quickTemplateDao: QuickTemplateDao,
        familyMemoryDao: FamilyMemoryDao
    ): RelativeRepository {
        return RelativeRepository(
            database = database,
            relativeDao = relativeDao,
            communicationLogDao = communicationLogDao,
            quickTemplateDao = quickTemplateDao,
            familyMemoryDao = familyMemoryDao
        )
    }
}
