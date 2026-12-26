package io.github.omar0o.silah.core.di

import io.github.omar0o.silah.data.CommunicationLogDao
import io.github.omar0o.silah.data.FamilyMemoryDao
import io.github.omar0o.silah.data.QuickTemplateDao
import io.github.omar0o.silah.data.RelativeDao
import io.github.omar0o.silah.data.RelativeRepository
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object RepositoryModule {

    @Provides
    @Singleton
    fun provideRelativeRepository(
        relativeDao: RelativeDao,
        communicationLogDao: CommunicationLogDao,
        quickTemplateDao: QuickTemplateDao,
        familyMemoryDao: FamilyMemoryDao
    ): RelativeRepository {
        return RelativeRepository(
            relativeDao = relativeDao,
            communicationLogDao = communicationLogDao,
            quickTemplateDao = quickTemplateDao,
            familyMemoryDao = familyMemoryDao
        )
    }
}
