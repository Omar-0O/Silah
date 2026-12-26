package io.github.omar0o.silah.work

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import io.github.omar0o.silah.core.datastore.UserPreferencesRepository
import io.github.omar0o.silah.core.util.SilaLogger
import io.github.omar0o.silah.data.AppDatabase
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

/**
 * BroadcastReceiver triggered by AlarmManager even when the app is killed or device is in Doze mode.
 */
class AlarmReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent?) {
        val pendingResult = goAsync()

        CoroutineScope(Dispatchers.IO).launch {
            try {
                val prefs = UserPreferencesRepository.from(context).getInitialPreferences()

                if (prefs.prefNotifyDueRelatives) {
                    val db = AppDatabase.getDatabase(context)
                    val relatives = db.relativeDao().getAllRelativesOnce()
                    val now = System.currentTimeMillis()

                    for (relative in relatives) {
                        val isDue = if (relative.lastContactDate <= 0L) {
                            true
                        } else {
                            val diffDays = ((now - relative.lastContactDate) / 86_400_000L).toInt()
                            diffDays >= relative.contactIntervalDays
                        }

                        if (isDue && !ReminderScheduler.wasNotifiedToday(context, relative.id, now)) {
                            SilaNotificationHelper.sendKinshipNotification(
                                context = context,
                                relative = relative,
                                lang = prefs.selectedLanguage,
                                userName = prefs.userName
                            )
                            ReminderScheduler.markNotifiedToday(context, relative.id, now)
                        }
                    }
                }

                ReminderScheduler.scheduleDailyReminder(context)
            } catch (e: Exception) {
                SilaLogger.e("AlarmReceiver", "Error in daily alarm receiver", e)
            } finally {
                pendingResult.finish()
            }
        }
    }
}
