package io.github.omar0o.silah.core.datastore

import androidx.compose.runtime.Immutable
import io.github.omar0o.silah.ui.theme.SilaFontOption

/**
 * Immutable data class representing the user's stored preferences in DataStore.
 */
@Immutable
data class UserPreferences(
    val isDarkMode: Boolean = false,
    val selectedLanguage: String = "ar",
    val selectedFont: SilaFontOption = SilaFontOption.ALMARAI,
    val userName: String = "",
    val userGender: String = "male",
    val userAvatarId: String = "avatar_01",
    val userPhotoPath: String? = null,
    val userPhotoTimestamp: Long = 0L,
    val reminderHour: Int = 19,
    val reminderMinute: Int = 0,
    val prefNotifyDueRelatives: Boolean = true,
    val prefNotifyEncouragement: Boolean = true,
    val prefNotifyMonthly: Boolean = true,
    val onboardingDone: Boolean = false,
    val appFirstLaunchTime: Long = 0L,
    val achievedMilestones: Set<String> = emptySet(),
    val lastSupportPromptTime: Long = 0L,
    val pendingNotifiedRelativeIds: Set<Int> = emptySet(),
    val lastNotifiedDate: String = "",
    val notifiedTodayIds: Set<Int> = emptySet()
)

data class WidgetConfig(
    val count: Int = 5,
    val sort: String = "due",
    val showStatus: Boolean = true
)
