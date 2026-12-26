package io.github.omar0o.silah.core.datastore

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.SharedPreferencesMigration
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import dagger.hilt.android.qualifiers.ApplicationContext
import io.github.omar0o.silah.ui.theme.SilaFontOption
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import java.io.IOException
import javax.inject.Inject
import javax.inject.Singleton

private val Context.userDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "user_preferences",
    produceMigrations = { context ->
        listOf(
            SharedPreferencesMigration(context, "app_settings"),
            SharedPreferencesMigration(context, "silah_prefs"),
            SharedPreferencesMigration(context, "sila_widget_prefs")
        )
    }
)

@Singleton
open class UserPreferencesRepository @Inject constructor(
    @param:ApplicationContext private val context: Context
) {
    private val dataStore: DataStore<Preferences> by lazy { context.applicationContext.userDataStore }

    companion object {
        val KEY_DARK_MODE = booleanPreferencesKey("dark_mode")
        val KEY_SELECTED_LANGUAGE = stringPreferencesKey("selected_language")
        val KEY_SELECTED_FONT = stringPreferencesKey("selected_font")
        val KEY_USER_NAME = stringPreferencesKey("user_name")
        val KEY_USER_GENDER = stringPreferencesKey("user_gender")
        val KEY_USER_AVATAR_ID = stringPreferencesKey("user_avatar_id")
        val KEY_USER_PHOTO_PATH = stringPreferencesKey("user_photo_path")
        val KEY_USER_PHOTO_TS = longPreferencesKey("user_photo_ts")
        val KEY_REMINDER_HOUR = intPreferencesKey("reminder_hour")
        val KEY_REMINDER_MINUTE = intPreferencesKey("reminder_minute")
        val KEY_PREF_NOTIFY_DUE_RELATIVES = booleanPreferencesKey("pref_notify_due_relatives")
        val KEY_PREF_NOTIFY_ENCOURAGEMENT = booleanPreferencesKey("pref_notify_encouragement")
        val KEY_PREF_NOTIFY_MONTHLY = booleanPreferencesKey("pref_notify_monthly")
        val KEY_ONBOARDING_DONE = booleanPreferencesKey("onboarding_done")
        val KEY_APP_FIRST_LAUNCH_TIME = longPreferencesKey("app_first_launch_time")
        val KEY_ACHIEVED_MILESTONES = stringSetPreferencesKey("achieved_milestones")
        val KEY_LAST_SUPPORT_PROMPT_TIME = longPreferencesKey("last_support_prompt_time")
        val KEY_PENDING_NOTIFICATION_IDS = stringSetPreferencesKey("pending_confirmation_relatives")
        val KEY_LAST_NOTIFIED_DATE = stringPreferencesKey("last_notified_date")
        val KEY_NOTIFIED_TODAY_IDS = stringSetPreferencesKey("notified_today_ids")

        fun from(context: Context): UserPreferencesRepository =
            UserPreferencesRepository(context.applicationContext)

        private fun widgetCountKey(widgetId: Int) = intPreferencesKey("widget_${widgetId}_count")
        private fun widgetSortKey(widgetId: Int) = stringPreferencesKey("widget_${widgetId}_sort")
        private fun widgetShowStatusKey(widgetId: Int) = booleanPreferencesKey("widget_${widgetId}_show_status")
    }

    open val userPreferencesFlow: Flow<UserPreferences> by lazy {
        dataStore.data
            .catch { exception ->
                if (exception is IOException) {
                    emit(emptyPreferences())
                } else {
                    throw exception
                }
            }
            .map { preferences -> mapToUserPreferences(preferences) }
    }

    private fun mapToUserPreferences(preferences: Preferences): UserPreferences {
        return UserPreferences(
            isDarkMode = preferences[KEY_DARK_MODE] ?: false,
            selectedLanguage = preferences[KEY_SELECTED_LANGUAGE] ?: "ar",
            selectedFont = SilaFontOption.fromId(preferences[KEY_SELECTED_FONT]),
            userName = preferences[KEY_USER_NAME] ?: "",
            userGender = preferences[KEY_USER_GENDER] ?: "male",
            userAvatarId = preferences[KEY_USER_AVATAR_ID] ?: "avatar_01",
            userPhotoPath = preferences[KEY_USER_PHOTO_PATH],
            userPhotoTimestamp = preferences[KEY_USER_PHOTO_TS] ?: 0L,
            reminderHour = preferences[KEY_REMINDER_HOUR] ?: 19,
            reminderMinute = preferences[KEY_REMINDER_MINUTE] ?: 0,
            prefNotifyDueRelatives = preferences[KEY_PREF_NOTIFY_DUE_RELATIVES] ?: true,
            prefNotifyEncouragement = preferences[KEY_PREF_NOTIFY_ENCOURAGEMENT] ?: true,
            prefNotifyMonthly = preferences[KEY_PREF_NOTIFY_MONTHLY] ?: true,
            onboardingDone = preferences[KEY_ONBOARDING_DONE] ?: false,
            appFirstLaunchTime = preferences[KEY_APP_FIRST_LAUNCH_TIME] ?: 0L,
            achievedMilestones = preferences[KEY_ACHIEVED_MILESTONES] ?: emptySet(),
            lastSupportPromptTime = preferences[KEY_LAST_SUPPORT_PROMPT_TIME] ?: 0L,
            pendingNotifiedRelativeIds = (preferences[KEY_PENDING_NOTIFICATION_IDS] ?: emptySet())
                .mapNotNull { it.toIntOrNull() }
                .toSet(),
            lastNotifiedDate = preferences[KEY_LAST_NOTIFIED_DATE] ?: "",
            notifiedTodayIds = (preferences[KEY_NOTIFIED_TODAY_IDS] ?: emptySet())
                .mapNotNull { it.toIntOrNull() }
                .toSet()
        )
    }

    open suspend fun getInitialPreferences(): UserPreferences {
        return try {
            mapToUserPreferences(dataStore.data.first())
        } catch (_: Exception) {
            UserPreferences()
        }
    }

    open suspend fun setDarkMode(enabled: Boolean) {
        dataStore.edit { it[KEY_DARK_MODE] = enabled }
    }

    open suspend fun setSelectedLanguage(langCode: String) {
        dataStore.edit { it[KEY_SELECTED_LANGUAGE] = langCode }
    }

    open suspend fun setSelectedFont(font: SilaFontOption) {
        dataStore.edit { it[KEY_SELECTED_FONT] = font.id }
    }

    open suspend fun setUserProfile(name: String, gender: String) {
        dataStore.edit {
            it[KEY_USER_NAME] = name
            it[KEY_USER_GENDER] = gender
        }
    }

    open suspend fun setUserAvatarId(avatarId: String) {
        dataStore.edit { it[KEY_USER_AVATAR_ID] = avatarId }
    }

    open suspend fun setUserPhoto(path: String?, timestamp: Long) {
        dataStore.edit {
            if (path != null) {
                it[KEY_USER_PHOTO_PATH] = path
            } else {
                it.remove(KEY_USER_PHOTO_PATH)
            }
            it[KEY_USER_PHOTO_TS] = timestamp
        }
    }

    open suspend fun setReminderTime(hour: Int, minute: Int) {
        dataStore.edit {
            it[KEY_REMINDER_HOUR] = hour
            it[KEY_REMINDER_MINUTE] = minute
        }
    }

    open suspend fun setPrefNotifyDueRelatives(enabled: Boolean) {
        dataStore.edit { it[KEY_PREF_NOTIFY_DUE_RELATIVES] = enabled }
    }

    open suspend fun setPrefNotifyEncouragement(enabled: Boolean) {
        dataStore.edit { it[KEY_PREF_NOTIFY_ENCOURAGEMENT] = enabled }
    }

    open suspend fun setPrefNotifyMonthly(enabled: Boolean) {
        dataStore.edit { it[KEY_PREF_NOTIFY_MONTHLY] = enabled }
    }

    open suspend fun setOnboardingDone(done: Boolean) {
        dataStore.edit { it[KEY_ONBOARDING_DONE] = done }
    }

    open suspend fun setAppFirstLaunchTime(time: Long) {
        dataStore.edit { it[KEY_APP_FIRST_LAUNCH_TIME] = time }
    }

    open suspend fun ensureFirstLaunchTimeRecorded(nowMillis: Long = System.currentTimeMillis()): Long {
        var recorded = nowMillis
        dataStore.edit { prefs ->
            val existing = prefs[KEY_APP_FIRST_LAUNCH_TIME] ?: 0L
            if (existing > 0L) {
                recorded = existing
            } else {
                prefs[KEY_APP_FIRST_LAUNCH_TIME] = nowMillis
                recorded = nowMillis
            }
        }
        return recorded
    }

    open suspend fun addAchievedMilestone(milestoneId: String) {
        dataStore.edit {
            val current = it[KEY_ACHIEVED_MILESTONES] ?: emptySet()
            it[KEY_ACHIEVED_MILESTONES] = current + milestoneId
        }
    }

    open suspend fun setLastSupportPromptTime(time: Long) {
        dataStore.edit { it[KEY_LAST_SUPPORT_PROMPT_TIME] = time }
    }

    open suspend fun wasNotifiedToday(relativeId: Int, todayKey: String): Boolean {
        val prefs = dataStore.data.first()
        if (prefs[KEY_LAST_NOTIFIED_DATE] != todayKey) return false
        return (prefs[KEY_NOTIFIED_TODAY_IDS] ?: emptySet()).contains(relativeId.toString())
    }

    open suspend fun markNotifiedToday(relativeId: Int, todayKey: String) {
        dataStore.edit { prefs ->
            val existingIds = if (prefs[KEY_LAST_NOTIFIED_DATE] == todayKey) {
                prefs[KEY_NOTIFIED_TODAY_IDS] ?: emptySet()
            } else {
                emptySet()
            }
            prefs[KEY_LAST_NOTIFIED_DATE] = todayKey
            prefs[KEY_NOTIFIED_TODAY_IDS] = existingIds + relativeId.toString()

            val pending = prefs[KEY_PENDING_NOTIFICATION_IDS] ?: emptySet()
            prefs[KEY_PENDING_NOTIFICATION_IDS] = pending + relativeId.toString()
        }
    }

    open suspend fun addPendingNotifiedRelative(relativeId: Int) {
        dataStore.edit { prefs ->
            val current = prefs[KEY_PENDING_NOTIFICATION_IDS] ?: emptySet()
            prefs[KEY_PENDING_NOTIFICATION_IDS] = current + relativeId.toString()
        }
    }

    open suspend fun removePendingNotifiedRelative(relativeId: Int) {
        dataStore.edit { prefs ->
            val current = prefs[KEY_PENDING_NOTIFICATION_IDS] ?: emptySet()
            if (current.contains(relativeId.toString())) {
                prefs[KEY_PENDING_NOTIFICATION_IDS] = current - relativeId.toString()
            }
        }
    }

    open suspend fun getPendingNotifiedRelativeIds(): Set<Int> {
        val prefs = dataStore.data.first()
        return (prefs[KEY_PENDING_NOTIFICATION_IDS] ?: emptySet())
            .mapNotNull { it.toIntOrNull() }
            .toSet()
    }

    open suspend fun clearAllPendingNotifiedRelatives() {
        dataStore.edit { prefs -> prefs.remove(KEY_PENDING_NOTIFICATION_IDS) }
    }

    open suspend fun getWidgetConfig(widgetId: Int): WidgetConfig {
        val prefs = dataStore.data.first()
        return WidgetConfig(
            count = prefs[widgetCountKey(widgetId)] ?: 5,
            sort = prefs[widgetSortKey(widgetId)] ?: "due",
            showStatus = prefs[widgetShowStatusKey(widgetId)] ?: true
        )
    }

    open suspend fun saveWidgetConfig(widgetId: Int, config: WidgetConfig) {
        dataStore.edit { prefs ->
            prefs[widgetCountKey(widgetId)] = config.count
            prefs[widgetSortKey(widgetId)] = config.sort
            prefs[widgetShowStatusKey(widgetId)] = config.showStatus
        }
    }
}
