package io.github.omar0o.silah

import android.content.Context
import android.net.Uri
import androidx.test.core.app.ApplicationProvider
import io.github.omar0o.silah.core.datastore.UserPreferences
import io.github.omar0o.silah.core.datastore.UserPreferencesRepository
import io.github.omar0o.silah.core.platform.DailyReminderManager
import io.github.omar0o.silah.core.platform.DeviceContactReader
import io.github.omar0o.silah.core.platform.StringProvider
import io.github.omar0o.silah.core.platform.UserPhotoStorage
import io.github.omar0o.silah.core.platform.WidgetUpdater
import io.github.omar0o.silah.data.CommunicationLog
import io.github.omar0o.silah.data.CommunicationLogDao
import io.github.omar0o.silah.data.FamilyMemory
import io.github.omar0o.silah.data.FamilyMemoryDao
import io.github.omar0o.silah.data.QuickTemplate
import io.github.omar0o.silah.data.QuickTemplateDao
import io.github.omar0o.silah.data.Relative
import io.github.omar0o.silah.data.RelativeDao
import io.github.omar0o.silah.data.RelativeRepository
import io.github.omar0o.silah.data.model.CommunicationType
import io.github.omar0o.silah.data.model.DeviceContact
import io.github.omar0o.silah.data.model.MessageOccasion
import io.github.omar0o.silah.data.model.RelationshipDegree
import io.github.omar0o.silah.data.model.RelativeGender
import io.github.omar0o.silah.data.model.RelativeStatus
import io.github.omar0o.silah.domain.usecase.BackupRestoreUseCase
import io.github.omar0o.silah.domain.usecase.CalculateRelativeStatusUseCase
import io.github.omar0o.silah.domain.usecase.ClassifyRelationshipUseCase
import io.github.omar0o.silah.domain.usecase.GenerateMessageUseCase
import io.github.omar0o.silah.domain.usecase.GetFilteredRelativesUseCase
import io.github.omar0o.silah.ui.theme.SilaFontOption
import io.github.omar0o.silah.viewmodel.RelativeSheetState
import io.github.omar0o.silah.viewmodel.RelativeViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@OptIn(ExperimentalCoroutinesApi::class)
@RunWith(RobolectricTestRunner::class)
class RelativeViewModelTest {

    private val testDispatcher = StandardTestDispatcher()
    private lateinit var fakeRelativeDao: FakeRelativeDao
    private lateinit var fakeLogDao: FakeCommunicationLogDao
    private lateinit var fakeRepo: RelativeRepository
    private lateinit var fakePrefs: FakeUserPreferencesRepository
    private lateinit var viewModel: RelativeViewModel
    private var widgetRefreshCount = 0

    @Before
    fun setup() {
        Dispatchers.setMain(testDispatcher)
        widgetRefreshCount = 0
        fakeRelativeDao = FakeRelativeDao()
        fakeLogDao = FakeCommunicationLogDao()
        fakeRepo = RelativeRepository(
            relativeDao = fakeRelativeDao,
            communicationLogDao = fakeLogDao,
            quickTemplateDao = FakeQuickTemplateDao(),
            familyMemoryDao = FakeFamilyMemoryDao()
        )
        fakePrefs = FakeUserPreferencesRepository(ApplicationProvider.getApplicationContext())
        viewModel = RelativeViewModel(
            repository = fakeRepo,
            userPreferencesRepository = fakePrefs,
            getFilteredRelativesUseCase = GetFilteredRelativesUseCase(),
            calculateRelativeStatusUseCase = CalculateRelativeStatusUseCase(),
            backupRestoreUseCase = BackupRestoreUseCase(fakeRepo),
            classifyRelationshipUseCase = ClassifyRelationshipUseCase(),
            generateMessageUseCase = GenerateMessageUseCase(FakeStringProvider()),
            widgetUpdater = object : WidgetUpdater {
                override fun refreshWidgets() { widgetRefreshCount++ }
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
        viewModel.ioDispatcher = testDispatcher
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun testSheetStateTransitions() {
        assertEquals(RelativeSheetState.Closed, viewModel.sheetState.value)

        viewModel.openAddRelativeDialog()
        assertEquals(RelativeSheetState.AddEditRelative(relativeId = null), viewModel.sheetState.value)

        viewModel.openEditRelativeDialog(42)
        assertEquals(RelativeSheetState.AddEditRelative(relativeId = 42), viewModel.sheetState.value)

        viewModel.openRecordLogSheet(7)
        assertEquals(RelativeSheetState.RecordLog(relativeId = 7), viewModel.sheetState.value)

        viewModel.openSheet(RelativeSheetState.ConfirmDelete(relativeId = 7))
        assertEquals(RelativeSheetState.ConfirmDelete(relativeId = 7), viewModel.sheetState.value)

        viewModel.openSettingsDialog()
        assertEquals(RelativeSheetState.Settings, viewModel.sheetState.value)

        viewModel.closeSheet()
        assertEquals(RelativeSheetState.Closed, viewModel.sheetState.value)
    }

    @Test
    fun testSuggestRelationshipDegree() {
        assertEquals(RelationshipDegree.PARENTS, viewModel.suggestRelationshipDegree("أمي الحبيبة"))
        assertEquals(RelationshipDegree.PARENTS, viewModel.suggestRelationshipDegree("ماما غادة"))
        assertEquals(RelationshipDegree.PARENTS, viewModel.suggestRelationshipDegree("والدي العزيز"))
        assertEquals(RelationshipDegree.SIBLINGS, viewModel.suggestRelationshipDegree("أخي أحمد"))
        assertEquals(RelationshipDegree.SIBLINGS, viewModel.suggestRelationshipDegree("أختي مريم"))
        assertEquals(RelationshipDegree.UNCLES_AUNTS, viewModel.suggestRelationshipDegree("عمي محمد"))
        assertEquals(RelationshipDegree.UNCLES_AUNTS, viewModel.suggestRelationshipDegree("خالتي منى"))
        assertEquals(RelationshipDegree.OTHER, viewModel.suggestRelationshipDegree("سعيد"))
    }

    @Test
    fun testGetRelativeStatus_fourFigmaStates() {
        val neverCalled = Relative(id = 1, name = "حسن", phone = "010", relationshipDegree = RelationshipDegree.OTHER, lastContactDate = 0L, contactIntervalDays = 7)
        assertEquals(RelativeStatus.WARM, viewModel.getRelativeStatus(neverCalled))

        val recent = neverCalled.copy(lastContactDate = System.currentTimeMillis())
        assertEquals(RelativeStatus.GOOD, viewModel.getRelativeStatus(recent))

        val dueSoon = neverCalled.copy(lastContactDate = System.currentTimeMillis() - (4 * 86_400_000L))
        assertEquals(RelativeStatus.DUE_SOON, viewModel.getRelativeStatus(dueSoon))

        val overdue = neverCalled.copy(lastContactDate = System.currentTimeMillis() - (10 * 86_400_000L))
        assertEquals(RelativeStatus.OVERDUE, viewModel.getRelativeStatus(overdue))
    }

    @Test
    fun testRecordCommunicationUpdatesLastContactDateAndUndoRestoresIt() = runTest {
        val originalDate = 1000L
        fakeRelativeDao.insertRelative(
            Relative(id = 5, name = "خالتي منى", phone = "010", relationshipDegree = RelationshipDegree.UNCLES_AUNTS, lastContactDate = originalDate, contactIntervalDays = 7)
        )

        val logTime = 50_000L
        viewModel.recordCommunication(relativeId = 5, type = CommunicationType.CALL, notes = "مكالمة سريعة", timestamp = logTime)
        advanceUntilIdle()

        val updated = fakeRelativeDao.getRelativeById(5)
        assertNotNull(updated)
        assertEquals(logTime, updated?.lastContactDate)
        assertNotNull(viewModel.lastUndoableCommunication.value)
        assertTrue(widgetRefreshCount >= 1)

        viewModel.undoLastCommunication()
        advanceUntilIdle()

        assertNull(viewModel.lastUndoableCommunication.value)
        assertEquals(originalDate, fakeRelativeDao.getRelativeById(5)?.lastContactDate)
        assertTrue(fakeLogDao.getAllLogsOnce().isEmpty())
    }

    @Test
    fun testPreferencesAndFontSelection() = runTest {
        viewModel.selectLanguage("en")
        viewModel.toggleDarkMode(true)
        viewModel.selectFont(SilaFontOption.CAIRO)
        viewModel.saveUserProfile("عمر", "male")
        advanceUntilIdle()

        assertEquals("en", viewModel.selectedLanguage.value)
        assertTrue(viewModel.isDarkMode.value)
        assertEquals(SilaFontOption.CAIRO, viewModel.selectedFont.value)
        assertEquals("عمر", viewModel.userName.value)
    }

    @Test
    fun testGenerateLocalSmartMessageDelegatesToUseCase() {
        val msg = viewModel.generateLocalSmartMessage(
            name = "مريم",
            degree = RelationshipDegree.SIBLINGS,
            occasion = MessageOccasion.FRIDAY,
            gender = RelativeGender.FEMALE
        )
        assertTrue(msg.contains("مريم"))
    }

    // ── Lightweight In-Memory Fakes ──────────────────────────────────────────

    private class FakeRelativeDao : RelativeDao {
        private val items = MutableStateFlow<List<Relative>>(emptyList())
        private var nextId = 1

        override fun getAllRelatives(): Flow<List<Relative>> = items.asStateFlow()
        override suspend fun getAllRelativesOnce(): List<Relative> = items.value
        override suspend fun getRelativeById(id: Int): Relative? = items.value.firstOrNull { it.id == id }

        override suspend fun insertRelative(relative: Relative): Long {
            val id = if (relative.id == 0) nextId++ else relative.id
            val stored = relative.copy(id = id)
            items.value = items.value.filterNot { it.id == id } + stored
            return id.toLong()
        }

        override suspend fun insertRelatives(relatives: List<Relative>) {
            relatives.forEach { insertRelative(it) }
        }

        override suspend fun updateRelative(relative: Relative) {
            items.value = items.value.map { if (it.id == relative.id) relative else it }
        }

        override suspend fun updateLastContactDate(relativeId: Int, timestamp: Long) {
            items.value = items.value.map { if (it.id == relativeId) it.copy(lastContactDate = timestamp) else it }
        }

        override suspend fun deleteRelative(relative: Relative) {
            items.value = items.value.filterNot { it.id == relative.id }
        }
    }

    private class FakeCommunicationLogDao : CommunicationLogDao {
        private val items = MutableStateFlow<List<CommunicationLog>>(emptyList())
        private var nextId = 1

        override fun getLogsForRelative(relativeId: Int): Flow<List<CommunicationLog>> =
            items.map { list -> list.filter { it.relativeId == relativeId }.sortedByDescending { it.timestamp } }

        override fun getAllLogs(): Flow<List<CommunicationLog>> = items.asStateFlow()
        override suspend fun getAllLogsOnce(): List<CommunicationLog> = items.value

        override suspend fun insertLog(log: CommunicationLog): Long {
            val id = if (log.id == 0) nextId++ else log.id
            items.value = items.value + log.copy(id = id)
            return id.toLong()
        }

        override suspend fun deleteLogById(logId: Int) {
            items.value = items.value.filterNot { it.id == logId }
        }

        override suspend fun existsLogAt(relativeId: Int, timestamp: Long): Int =
            items.value.count { it.relativeId == relativeId && it.timestamp == timestamp }

        override suspend fun deleteLogsForRelative(relativeId: Int) {
            items.value = items.value.filterNot { it.relativeId == relativeId }
        }
    }

    private class FakeQuickTemplateDao : QuickTemplateDao {
        override fun getAllTemplates(): Flow<List<QuickTemplate>> = MutableStateFlow(emptyList())
        override suspend fun getAllTemplatesOnce(): List<QuickTemplate> = emptyList()
        override suspend fun insertTemplate(template: QuickTemplate) = Unit
        override suspend fun insertTemplates(templates: List<QuickTemplate>) = Unit
        override suspend fun deleteTemplate(template: QuickTemplate) = Unit
    }

    private class FakeFamilyMemoryDao : FamilyMemoryDao {
        override fun getAllMemories(): Flow<List<FamilyMemory>> = MutableStateFlow(emptyList())
        override fun getMemoriesForRelative(relativeId: Int): Flow<List<FamilyMemory>> = MutableStateFlow(emptyList())
        override suspend fun insertMemory(memory: FamilyMemory) = Unit
        override suspend fun deleteMemory(memory: FamilyMemory) = Unit
        override suspend fun deleteMemoriesForRelative(relativeId: Int) = Unit
    }

    private class FakeUserPreferencesRepository(context: Context) : UserPreferencesRepository(context) {
        private val state = MutableStateFlow(UserPreferences())
        override val userPreferencesFlow: Flow<UserPreferences> = state.asStateFlow()
        override suspend fun getInitialPreferences(): UserPreferences = state.value
        override suspend fun setDarkMode(enabled: Boolean) { state.value = state.value.copy(isDarkMode = enabled) }
        override suspend fun setSelectedLanguage(langCode: String) { state.value = state.value.copy(selectedLanguage = langCode) }
        override suspend fun setSelectedFont(font: SilaFontOption) { state.value = state.value.copy(selectedFont = font) }
        override suspend fun setUserProfile(name: String, gender: String) { state.value = state.value.copy(userName = name, userGender = gender) }
        override suspend fun removePendingNotifiedRelative(relativeId: Int) {
            state.value = state.value.copy(pendingNotifiedRelativeIds = state.value.pendingNotifiedRelativeIds - relativeId)
        }
        override suspend fun getPendingNotifiedRelativeIds(): Set<Int> = state.value.pendingNotifiedRelativeIds
        override suspend fun ensureFirstLaunchTimeRecorded(nowMillis: Long): Long = nowMillis
    }

    private class FakeStringProvider : StringProvider {
        override fun getString(resId: Int, vararg formatArgs: Any): String =
            if (formatArgs.isEmpty()) "msg" else formatArgs.joinToString(" ")
    }
}
