package io.github.omar0o.silah.core.di

import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import io.github.omar0o.silah.core.platform.AndroidDailyReminderManager
import io.github.omar0o.silah.core.platform.AndroidDeviceContactReader
import io.github.omar0o.silah.core.platform.AndroidUserPhotoStorage
import io.github.omar0o.silah.core.platform.AndroidWidgetUpdater
import io.github.omar0o.silah.core.platform.ContextStringProvider
import io.github.omar0o.silah.core.platform.DailyReminderManager
import io.github.omar0o.silah.core.platform.DeviceContactReader
import io.github.omar0o.silah.core.platform.StringProvider
import io.github.omar0o.silah.core.platform.UserPhotoStorage
import io.github.omar0o.silah.core.platform.WidgetUpdater
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class PlatformModule {

    @Binds
    @Singleton
    abstract fun bindStringProvider(impl: ContextStringProvider): StringProvider

    @Binds
    @Singleton
    abstract fun bindWidgetUpdater(impl: AndroidWidgetUpdater): WidgetUpdater

    @Binds
    @Singleton
    abstract fun bindDailyReminderManager(impl: AndroidDailyReminderManager): DailyReminderManager

    @Binds
    @Singleton
    abstract fun bindUserPhotoStorage(impl: AndroidUserPhotoStorage): UserPhotoStorage

    @Binds
    @Singleton
    abstract fun bindDeviceContactReader(impl: AndroidDeviceContactReader): DeviceContactReader
}
