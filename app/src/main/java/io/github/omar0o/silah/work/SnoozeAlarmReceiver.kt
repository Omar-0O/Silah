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
 * Fired by AlarmManager after a snooze period (6 hours).
 */
class SnoozeAlarmReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent?) {
        val relativeId = intent?.getIntExtra(NotificationActionReceiver.EXTRA_RELATIVE_ID, -1) ?: -1
        if (relativeId == -1) return

        val pendingResult = goAsync()

        CoroutineScope(Dispatchers.IO).launch {
            try {
                val db = AppDatabase.getDatabase(context)
                val relative = db.relativeDao().getRelativeById(relativeId) ?: return@launch
                val prefs = UserPreferencesRepository.from(context).getInitialPreferences()

                SilaNotificationHelper.sendKinshipNotification(
                    context = context,
                    relative = relative,
                    lang = prefs.selectedLanguage,
                    userName = prefs.userName
                )
            } catch (e: Exception) {
                SilaLogger.e("SnoozeAlarmReceiver", "Error in snooze alarm receiver", e)
            } finally {
                pendingResult.finish()
            }
        }
    }
}
