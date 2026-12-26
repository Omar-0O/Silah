package io.github.omar0o.silah.viewmodel

import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import io.github.omar0o.silah.core.datastore.UserPreferencesRepository
import io.github.omar0o.silah.core.platform.DailyReminderManager
import io.github.omar0o.silah.core.platform.DeviceContactReader
import io.github.omar0o.silah.core.platform.UserPhotoStorage
import io.github.omar0o.silah.core.platform.WidgetUpdater
import io.github.omar0o.silah.core.util.DateUtils
import io.github.omar0o.silah.core.util.SilaLogger
import io.github.omar0o.silah.data.BackupManager
import io.github.omar0o.silah.data.CommunicationLog
import io.github.omar0o.silah.data.FamilyMemory
import io.github.omar0o.silah.data.QuickTemplate
import io.github.omar0o.silah.data.Relative
import io.github.omar0o.silah.data.RelativeRepository
import io.github.omar0o.silah.data.UndoableCommunication
import io.github.omar0o.silah.data.model.CommunicationType
import io.github.omar0o.silah.data.model.DeviceContact
import io.github.omar0o.silah.data.model.MessageOccasion
import io.github.omar0o.silah.data.model.RelationshipDegree
import io.github.omar0o.silah.data.model.RelativeGender
import io.github.omar0o.silah.data.model.RelativeStatus
import io.github.omar0o.silah.data.model.TemplateCategory
import io.github.omar0o.silah.domain.usecase.BackupRestoreUseCase
import io.github.omar0o.silah.domain.usecase.CalculateRelativeStatusUseCase
import io.github.omar0o.silah.domain.usecase.ClassifyRelationshipUseCase
import io.github.omar0o.silah.domain.usecase.GenerateMessageUseCase
import io.github.omar0o.silah.domain.usecase.GetFilteredRelativesUseCase
import io.github.omar0o.silah.ui.theme.SilaFontOption
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.util.Calendar
import javax.inject.Inject

sealed interface AppAction {
    data object ExportBackup : AppAction
    data object ImportBackup : AppAction
    data object PickContact : AppAction
}

enum class RelativeSortOrder {
    URGENCY,
    DEGREE,
    NAME,
    LAST_CONTACT
}

/**
 * Pure [ViewModel] (no [android.app.Application] / Context reference) — 100% JVM unit-testable.
 */
@HiltViewModel
class RelativeViewModel @Inject constructor(
    private val repository: RelativeRepository,
    private val userPreferencesRepository: UserPreferencesRepository,
    private val getFilteredRelativesUseCase: GetFilteredRelativesUseCase,
    private val calculateRelativeStatusUseCase: CalculateRelativeStatusUseCase,
    private val backupRestoreUseCase: BackupRestoreUseCase,
    private val classifyRelationshipUseCase: ClassifyRelationshipUseCase,
    private val generateMessageUseCase: GenerateMessageUseCase,
    private val widgetUpdater: WidgetUpdater,
    private val reminderManager: DailyReminderManager,
    private val userPhotoStorage: UserPhotoStorage,
    private val deviceContactReader: DeviceContactReader
) : ViewModel() {

    @androidx.annotation.VisibleForTesting
    internal var ioDispatcher: CoroutineDispatcher = Dispatchers.IO

    // Raw database state flows
    val relatives: StateFlow<List<Relative>> = repository.allRelatives
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val logs: StateFlow<List<CommunicationLog>> = repository.allLogs
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val templates: StateFlow<List<QuickTemplate>> = repository.allTemplates
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val memories: StateFlow<List<FamilyMemory>> = repository.allMemories
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val streakDays: StateFlow<Int> = logs.combine(relatives) { logsList, _ ->
        DateUtils.calculateStreak(logsList.map { it.timestamp })
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0)

    val last7DaysActivity: StateFlow<List<Boolean>> = logs.combine(relatives) { logsList, _ ->
        DateUtils.getLast7DaysActivity(logsList.map { it.timestamp })
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), List(7) { false })

    // Search, Filter & Sort state
    val searchQuery = MutableStateFlow("")
    val selectedDegreeFilter = MutableStateFlow<RelationshipDegree?>(null)
    val sortOrder = MutableStateFlow(RelativeSortOrder.URGENCY)

    private val _snoozedRelativeIds = MutableStateFlow<Set<Int>>(emptySet())
    val snoozedRelativeIds: StateFlow<Set<Int>> = _snoozedRelativeIds.asStateFlow()

    val filteredRelatives: StateFlow<List<Relative>> = getFilteredRelativesUseCase(
        relatives = relatives,
        query = searchQuery,
        degreeFilter = selectedDegreeFilter
    ).stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // Unified Modal / Dialog / BottomSheet State (replaces ~14 separate dialog flows)
    private val _sheetState = MutableStateFlow<RelativeSheetState>(RelativeSheetState.Closed)
    val sheetState: StateFlow<RelativeSheetState> = _sheetState.asStateFlow()

    // Navigation & Check-in state
    val pendingNotifiedRelatives = MutableStateFlow<List<Relative>>(emptyList())
    val selectedRelativeForDetail = MutableStateFlow<Relative?>(null)
    val showWhyKinshipScreen = MutableStateFlow(false)

    // Undo support for quick-connected / logged communication actions
    private val _lastUndoableCommunication = MutableStateFlow<UndoableCommunication?>(null)
    val lastUndoableCommunication: StateFlow<UndoableCommunication?> = _lastUndoableCommunication.asStateFlow()

    // User Preferences (100% DataStore-backed)
    val isDarkMode = MutableStateFlow(false)
    val selectedLanguage = MutableStateFlow("ar")
    val selectedFont = MutableStateFlow(SilaFontOption.ALMARAI)
    val prefNotifyDueRelatives = MutableStateFlow(true)
    val prefNotifyEncouragement = MutableStateFlow(true)
    val prefNotifyMonthly = MutableStateFlow(true)
    val reminderHour = MutableStateFlow(19)
    val reminderMinute = MutableStateFlow(0)
    val userName = MutableStateFlow("")
    val userGender = MutableStateFlow("male")
    val userAvatarId = MutableStateFlow("avatar_01")
    val userPhotoPath = MutableStateFlow<String?>(null)
    val userPhotoTimestamp = MutableStateFlow(0L)
    val onboardingDone = MutableStateFlow(false)
    val appFirstLaunchTime = MutableStateFlow(0L)
    val backupResult = MutableStateFlow<BackupManager.BackupResult?>(null)

    // Device contacts / native picker state
    val deviceContacts = MutableStateFlow<List<DeviceContact>>(emptyList())
    val isLoadingContacts = MutableStateFlow(false)
    val pickedContactName = MutableStateFlow("")
    val pickedContactPhone = MutableStateFlow("")
    val hasPendingPickedContact = MutableStateFlow(false)

    private val actionChannel = Channel<AppAction>(Channel.BUFFERED)
    val appActions = actionChannel.receiveAsFlow()

    init {
        viewModelScope.launch {
            userPreferencesRepository.userPreferencesFlow.collect { p ->
                isDarkMode.value = p.isDarkMode
                selectedLanguage.value = p.selectedLanguage
                selectedFont.value = p.selectedFont
                prefNotifyDueRelatives.value = p.prefNotifyDueRelatives
                prefNotifyEncouragement.value = p.prefNotifyEncouragement
                prefNotifyMonthly.value = p.prefNotifyMonthly
                reminderHour.value = p.reminderHour
                reminderMinute.value = p.reminderMinute
                userName.value = p.userName
                userGender.value = p.userGender
                userAvatarId.value = p.userAvatarId
                userPhotoPath.value = p.userPhotoPath
                userPhotoTimestamp.value = p.userPhotoTimestamp
                onboardingDone.value = p.onboardingDone
                appFirstLaunchTime.value = p.appFirstLaunchTime
            }
        }
        viewModelScope.launch {
            val recorded = userPreferencesRepository.ensureFirstLaunchTimeRecorded()
            if (appFirstLaunchTime.value == 0L) {
                appFirstLaunchTime.value = recorded
            }
        }
    }

    // Sheet State Transitions
    fun openSheet(state: RelativeSheetState) {
        _sheetState.value = state
    }

    fun closeSheet() {
        _sheetState.value = RelativeSheetState.Closed
    }

    fun openAddRelativeDialog() = openSheet(RelativeSheetState.AddEditRelative(relativeId = null))
    fun openEditRelativeDialog(relativeId: Int) = openSheet(RelativeSheetState.AddEditRelative(relativeId = relativeId))
    fun openSettingsDialog() = openSheet(RelativeSheetState.Settings)
    fun closeSettingsDialog() {
        if (_sheetState.value == RelativeSheetState.Settings) closeSheet()
    }
    fun openSupportSilaDialog() = openSheet(RelativeSheetState.SupportSila)
    fun openRecordLogSheet(relativeId: Int) = openSheet(RelativeSheetState.RecordLog(relativeId))
    fun openLogsHistorySheet(relativeId: Int) = openSheet(RelativeSheetState.LogsHistory(relativeId))
    fun dismissKinshipCheckInDialog() {
        if (_sheetState.value == RelativeSheetState.KinshipCheckIn) closeSheet()
    }

    fun markOnboardingDone() {
        onboardingDone.value = true
        viewModelScope.launch { userPreferencesRepository.setOnboardingDone(true) }
    }

    fun onContactPicked(name: String, phone: String) {
        pickedContactName.value = name
        pickedContactPhone.value = phone
        hasPendingPickedContact.value = true
    }

    fun clearPickedContact() {
        pickedContactName.value = ""
        pickedContactPhone.value = ""
        hasPendingPickedContact.value = false
    }

    // CRUD for Relatives
    fun addRelative(
        name: String,
        phone: String,
        relationshipDegree: RelationshipDegree,
        intervalDays: Int,
        notes: String = "",
        photoUri: String? = null,
        gender: RelativeGender = RelativeGender.UNSPECIFIED
    ) {
        searchQuery.value = ""
        selectedDegreeFilter.value = null
        viewModelScope.launch(ioDispatcher) {
            val relative = Relative(
                name = name.trim(),
                phone = phone.trim(),
                relationshipDegree = relationshipDegree,
                contactIntervalDays = intervalDays,
                notes = notes.trim(),
                photoUri = photoUri,
                gender = gender
            )
            val id = repository.insertRelative(relative)
            val inserted = relative.copy(id = id.toInt())
            reminderManager.scheduleReminderForRelative(inserted)
            widgetUpdater.refreshWidgets()
        }
    }

    fun editRelative(
        original: Relative,
        newName: String,
        newPhone: String,
        newDegree: RelationshipDegree,
        newIntervalDays: Int,
        newNotes: String,
        newGender: RelativeGender = original.gender
    ) {
        viewModelScope.launch(ioDispatcher) {
            val updated = original.copy(
                name = newName.trim(),
                phone = newPhone.trim(),
                relationshipDegree = newDegree,
                contactIntervalDays = newIntervalDays,
                notes = newNotes.trim(),
                gender = newGender
            )
            repository.updateRelative(updated)
            reminderManager.scheduleReminderForRelative(updated)
            widgetUpdater.refreshWidgets()
        }
    }

    fun deleteRelative(relative: Relative) {
        viewModelScope.launch(ioDispatcher) {
            repository.deleteRelative(relative)
            reminderManager.cancelReminderForRelative(relative.id)
            widgetUpdater.refreshWidgets()
        }
    }

    fun updateRelativeInterval(relative: Relative, newIntervalDays: Int) {
        viewModelScope.launch(ioDispatcher) {
            val updated = relative.copy(contactIntervalDays = newIntervalDays)
            repository.updateRelative(updated)
            reminderManager.scheduleReminderForRelative(updated)
            widgetUpdater.refreshWidgets()
        }
    }

    // Use Case Delegations
    fun getRelativeStatus(relative: Relative): RelativeStatus = calculateRelativeStatusUseCase(relative)

    fun suggestRelationshipDegree(name: String): RelationshipDegree = classifyRelationshipUseCase(name)

    fun generateLocalSmartMessage(
        name: String,
        degree: RelationshipDegree,
        occasion: MessageOccasion,
        gender: RelativeGender = RelativeGender.UNSPECIFIED
    ): String = generateMessageUseCase(name, degree, occasion, gender)

    fun scheduleReminderForRelative(relative: Relative) = reminderManager.scheduleReminderForRelative(relative)
    fun cancelReminderForRelative(relativeId: Int) = reminderManager.cancelReminderForRelative(relativeId)
    fun setupDueNotificationsWorker() = reminderManager.setupDueNotificationsWorker()

    // Backup
    fun exportBackup(context: android.content.Context, uri: Uri) {
        viewModelScope.launch(ioDispatcher) {
            backupResult.value = backupRestoreUseCase.exportBackup(
                context, uri, relatives.value, logs.value, templates.value
            )
        }
    }

    fun importBackup(
        context: android.content.Context,
        uri: Uri,
        strategy: BackupManager.ImportConflictStrategy = BackupManager.ImportConflictStrategy.MERGE_NEW_ONLY
    ) {
        viewModelScope.launch(ioDispatcher) {
            val result = backupRestoreUseCase.importBackup(context, uri, strategy)
            backupResult.value = result
            if (result.success) widgetUpdater.refreshWidgets()
        }
    }

    fun clearBackupResult() {
        backupResult.value = null
    }

    fun suggestedBackupName(): String = BackupManager.suggestedFileName()

    // Navigation Helpers
    fun selectRelativeForDetail(relative: Relative) {
        selectedRelativeForDetail.value = relative
    }

    fun clearSelectedRelative() {
        selectedRelativeForDetail.value = null
    }

    fun openWhyKinshipScreen() {
        showWhyKinshipScreen.value = true
    }

    fun closeWhyKinshipScreen() {
        showWhyKinshipScreen.value = false
    }

    fun selectRelativeById(id: Int) {
        viewModelScope.launch {
            val relative = repository.getRelativeById(id)
            if (relative != null) {
                selectedRelativeForDetail.value = relative
            }
        }
    }

    fun triggerExport() { viewModelScope.launch { actionChannel.send(AppAction.ExportBackup) } }
    fun triggerImport() { viewModelScope.launch { actionChannel.send(AppAction.ImportBackup) } }
    fun triggerContactPicker() { viewModelScope.launch { actionChannel.send(AppAction.PickContact) } }
    fun launchContactPicker() { triggerContactPicker() }

    // Preferences
    fun toggleDarkMode(enabled: Boolean) {
        isDarkMode.value = enabled
        viewModelScope.launch { userPreferencesRepository.setDarkMode(enabled) }
    }

    fun selectLanguage(langCode: String) {
        selectedLanguage.value = langCode
        viewModelScope.launch { userPreferencesRepository.setSelectedLanguage(langCode) }
    }

    fun selectFont(font: SilaFontOption) {
        selectedFont.value = font
        viewModelScope.launch { userPreferencesRepository.setSelectedFont(font) }
    }

    fun updateReminderTime(hour: Int, minute: Int) {
        reminderHour.value = hour
        reminderMinute.value = minute
        viewModelScope.launch {
            userPreferencesRepository.setReminderTime(hour, minute)
            reminderManager.scheduleDailyReminder()
        }
    }

    fun toggleNotifyDueRelatives(enabled: Boolean) {
        prefNotifyDueRelatives.value = enabled
        viewModelScope.launch {
            userPreferencesRepository.setPrefNotifyDueRelatives(enabled)
            if (enabled) {
                reminderManager.scheduleDailyReminder()
            } else {
                reminderManager.cancelDailyReminder()
            }
        }
    }

    fun toggleNotifyEncouragement(enabled: Boolean) {
        prefNotifyEncouragement.value = enabled
        viewModelScope.launch { userPreferencesRepository.setPrefNotifyEncouragement(enabled) }
    }

    fun toggleNotifyMonthly(enabled: Boolean) {
        prefNotifyMonthly.value = enabled
        viewModelScope.launch { userPreferencesRepository.setPrefNotifyMonthly(enabled) }
    }

    fun saveUserProfile(name: String, gender: String) {
        userName.value = name
        userGender.value = gender
        viewModelScope.launch { userPreferencesRepository.setUserProfile(name, gender) }
    }

    fun saveUserAvatar(avatarId: String) {
        userAvatarId.value = avatarId
        viewModelScope.launch { userPreferencesRepository.setUserAvatarId(avatarId) }
    }

    fun setUserPhoto(uri: Uri) {
        viewModelScope.launch(ioDispatcher) {
            try {
                val saved = userPhotoStorage.saveUserPhoto(uri) ?: return@launch
                val (path, ts) = saved
                userPhotoPath.value = path
                userPhotoTimestamp.value = ts
                userPreferencesRepository.setUserPhoto(path, ts)
            } catch (e: Exception) {
                SilaLogger.e("RelativeViewModel", "Failed to save user photo", e)
            }
        }
    }

    fun removeUserPhoto() {
        viewModelScope.launch(ioDispatcher) {
            try {
                userPhotoStorage.deleteUserPhoto(userPhotoPath.value)
                val ts = System.currentTimeMillis()
                userPhotoPath.value = null
                userPhotoTimestamp.value = ts
                userAvatarId.value = "avatar_01"
                userPreferencesRepository.setUserPhoto(null, ts)
                userPreferencesRepository.setUserAvatarId("avatar_01")
            } catch (e: Exception) {
                SilaLogger.e("RelativeViewModel", "Failed to remove user photo", e)
            }
        }
    }

    // Atomic Communication Logging + Undo
    fun recordCommunication(
        relativeId: Int,
        type: CommunicationType,
        notes: String = "",
        timestamp: Long = System.currentTimeMillis()
    ) {
        viewModelScope.launch(ioDispatcher) {
            val token = repository.recordCommunication(
                relativeId = relativeId,
                type = type,
                notes = notes,
                timestamp = timestamp
            )
            _lastUndoableCommunication.value = token
            widgetUpdater.refreshWidgets()
        }
    }

    fun undoLastCommunication() {
        val token = _lastUndoableCommunication.value ?: return
        _lastUndoableCommunication.value = null
        viewModelScope.launch(ioDispatcher) {
            repository.undoCommunication(token)
            widgetUpdater.refreshWidgets()
        }
    }

    fun clearUndoableCommunication() {
        _lastUndoableCommunication.value = null
    }

    fun getLogsForRelative(relativeId: Int) = repository.getLogsForRelative(relativeId)

    fun getMemoriesForRelative(relativeId: Int) = repository.getMemoriesForRelative(relativeId)

    fun setSortOrder(order: RelativeSortOrder) {
        sortOrder.value = order
    }

    fun snoozeRelativeTomorrow(relative: Relative) {
        _snoozedRelativeIds.value = _snoozedRelativeIds.value + relative.id
        reminderManager.scheduleReminderForRelative(relative)
    }

    fun addMemory(
        relativeId: Int,
        relativeName: String,
        title: String,
        description: String,
        imagePath: String? = null
    ) {
        viewModelScope.launch(ioDispatcher) {
            repository.insertMemory(
                FamilyMemory(
                    relativeId = relativeId,
                    relativeName = relativeName.trim(),
                    title = title.trim(),
                    description = description.trim(),
                    imagePath = imagePath,
                    timestamp = System.currentTimeMillis()
                )
            )
        }
    }

    fun deleteMemory(memory: FamilyMemory) {
        viewModelScope.launch(ioDispatcher) {
            repository.deleteMemory(memory)
        }
    }

    fun addTemplate(
        title: String,
        content: String,
        category: TemplateCategory
    ) {
        viewModelScope.launch(ioDispatcher) {
            repository.insertTemplate(
                QuickTemplate(
                    title = title.trim(),
                    content = content.trim(),
                    category = category
                )
            )
        }
    }

    fun deleteTemplate(template: QuickTemplate) {
        viewModelScope.launch(ioDispatcher) {
            repository.deleteTemplate(template)
        }
    }

    fun confirmContactedFromDialog(
        relativeId: Int,
        notes: String = "تم تأكيد التواصل عند فتح التطبيق"
    ) {
        viewModelScope.launch(ioDispatcher) {
            val relative = repository.getRelativeById(relativeId) ?: return@launch
            val token = repository.recordCommunication(
                relativeId = relative.id,
                type = CommunicationType.CALL,
                notes = notes
            )
            _lastUndoableCommunication.value = token
            userPreferencesRepository.removePendingNotifiedRelative(relativeId)
            widgetUpdater.refreshWidgets()
        }
    }

    fun confirmAllContactedFromDialog() {
        viewModelScope.launch(ioDispatcher) {
            val now = System.currentTimeMillis()
            val currentPending = pendingNotifiedRelatives.value

            for (relative in currentPending) {
                repository.recordCommunication(
                    relativeId = relative.id,
                    type = CommunicationType.CALL,
                    notes = "تم تأكيد التواصل عند فتح التطبيق",
                    timestamp = now
                )
                userPreferencesRepository.removePendingNotifiedRelative(relative.id)
            }

            widgetUpdater.refreshWidgets()
            pendingNotifiedRelatives.value = emptyList()
            dismissKinshipCheckInDialog()
        }
    }

    fun checkPendingNotifiedRelatives() {
        viewModelScope.launch(ioDispatcher) {
            try {
                val pendingIds = userPreferencesRepository.getPendingNotifiedRelativeIds()
                if (pendingIds.isEmpty()) {
                    pendingNotifiedRelatives.value = emptyList()
                    dismissKinshipCheckInDialog()
                    return@launch
                }

                val cal = Calendar.getInstance().apply {
                    set(Calendar.HOUR_OF_DAY, 0)
                    set(Calendar.MINUTE, 0)
                    set(Calendar.SECOND, 0)
                    set(Calendar.MILLISECOND, 0)
                }
                val startOfToday = cal.timeInMillis

                val allRelatives = repository.getAllRelativesOnce()
                val uncontactedPending = allRelatives.filter { relative ->
                    pendingIds.contains(relative.id) && relative.lastContactDate < startOfToday
                }

                pendingNotifiedRelatives.value = uncontactedPending
                if (uncontactedPending.isNotEmpty()) {
                    openSheet(RelativeSheetState.KinshipCheckIn)
                } else {
                    dismissKinshipCheckInDialog()
                }
            } catch (e: Exception) {
                SilaLogger.e("RelativeViewModel", "Failed to check pending relatives", e)
            }
        }
    }

    fun fetchDeviceContacts() {
        viewModelScope.launch(ioDispatcher) {
            isLoadingContacts.value = true
            try {
                deviceContacts.value = deviceContactReader.readContacts()
            } finally {
                isLoadingContacts.value = false
            }
        }
    }
}
