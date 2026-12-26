package io.github.omar0o.silah.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import io.github.omar0o.silah.core.datastore.UserPreferencesRepository
import io.github.omar0o.silah.core.platform.DailyReminderManager
import io.github.omar0o.silah.ui.theme.SilaFontOption
import io.github.omar0o.silah.work.ReminderScheduler
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class SettingsViewModel @Inject constructor(
    private val userPreferencesRepository: UserPreferencesRepository,
    private val reminderManager: DailyReminderManager
) : ViewModel() {

    val isDarkMode = MutableStateFlow(false)
    val selectedLanguage = MutableStateFlow("ar")
    val selectedFont = MutableStateFlow(SilaFontOption.ALMARAI)

    val prefNotifyDueRelatives = MutableStateFlow(true)
    val prefNotifyEncouragement = MutableStateFlow(true)
    val prefNotifyMonthly = MutableStateFlow(true)

    val reminderHour = MutableStateFlow(ReminderScheduler.DEFAULT_REMINDER_HOUR)
    val reminderMinute = MutableStateFlow(ReminderScheduler.DEFAULT_REMINDER_MINUTE)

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
            }
        }
    }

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
}
