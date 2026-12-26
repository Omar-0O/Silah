package io.github.omar0o.silah

import android.content.Context
import android.net.Uri
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import io.github.omar0o.silah.core.datastore.UserPreferences
import io.github.omar0o.silah.core.datastore.UserPreferencesRepository
import io.github.omar0o.silah.core.platform.ContextStringProvider
import io.github.omar0o.silah.core.platform.DailyReminderManager
import io.github.omar0o.silah.core.platform.DeviceContactReader
import io.github.omar0o.silah.core.platform.UserPhotoStorage
import io.github.omar0o.silah.core.platform.WidgetUpdater
import io.github.omar0o.silah.data.AppDatabase
import io.github.omar0o.silah.data.Relative
import io.github.omar0o.silah.data.RelativeRepository
import io.github.omar0o.silah.data.model.DeviceContact
import io.github.omar0o.silah.domain.usecase.BackupRestoreUseCase
import io.github.omar0o.silah.domain.usecase.CalculateRelativeStatusUseCase
import io.github.omar0o.silah.domain.usecase.ClassifyRelationshipUseCase
import io.github.omar0o.silah.domain.usecase.GenerateMessageUseCase
import io.github.omar0o.silah.domain.usecase.GetFilteredRelativesUseCase
import io.github.omar0o.silah.ui.theme.Typography
import io.github.omar0o.silah.viewmodel.RelativeViewModel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class ExampleRobolectricTest {

    @Test
    fun `read string from context`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val appName = context.getString(R.string.app_name)
        assertNotNull(appName)
        assertTrue(appName.isNotEmpty())
    }

    @Test
    fun `test viewModel and typography initialization`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val db = Room.inMemoryDatabaseBuilder(context, AppDatabase::class.java)
            .allowMainThreadQueries()
            .build()
        val fakePrefsRepo = object : UserPreferencesRepository(context) {
            private val state = MutableStateFlow(UserPreferences())
            override val userPreferencesFlow: Flow<UserPreferences> = state.asStateFlow()
            override suspend fun getInitialPreferences(): UserPreferences = state.value
            override suspend fun ensureFirstLaunchTimeRecorded(nowMillis: Long): Long = nowMillis
        }
        try {
            val repo = RelativeRepository(database = db)
            val vm = RelativeViewModel(
                repository = repo,
                userPreferencesRepository = fakePrefsRepo,
                getFilteredRelativesUseCase = GetFilteredRelativesUseCase(),
                calculateRelativeStatusUseCase = CalculateRelativeStatusUseCase(),
                backupRestoreUseCase = BackupRestoreUseCase(repo),
                classifyRelationshipUseCase = ClassifyRelationshipUseCase(),
                generateMessageUseCase = GenerateMessageUseCase(ContextStringProvider(context)),
                widgetUpdater = object : WidgetUpdater {
                    override fun refreshWidgets() = Unit
                },
                reminderManager = object : DailyReminderManager {
                    override fun scheduleReminderForRelative(relative: Relative) = Unit
                    override fun cancelReminderForRelative(relativeId: Int) = Unit
                    override fun setupDueNotificationsWorker() = Unit
                    override fun scheduleDailyReminder() = Unit
                    override fun cancelDailyReminder() = Unit
                },
                userPhotoStorage = object : UserPhotoStorage {
                    override suspend fun saveUserPhoto(uri: Uri): Pair<String, Long>? = null
                    override suspend fun deleteUserPhoto(currentPath: String?) = Unit
                },
                deviceContactReader = object : DeviceContactReader {
                    override suspend fun readContacts(): List<DeviceContact> = emptyList()
                }
            )
            assertNotNull(vm)
            assertNotNull(Typography)
        } finally {
            db.close()
        }
    }
}
