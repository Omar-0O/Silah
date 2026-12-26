package io.github.omar0o.silah.work

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import android.os.PowerManager
import android.provider.Settings
import androidx.core.app.AlarmManagerCompat
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import io.github.omar0o.silah.core.datastore.UserPreferencesRepository
import io.github.omar0o.silah.core.util.SilaLogger
import kotlinx.coroutines.runBlocking
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import java.util.concurrent.TimeUnit

/**
 * Central scheduler for kinship reminder notifications (100% DataStore-backed).
 */
object ReminderScheduler {

    const val ACTION_DAILY_REMINDER = "io.github.omar0o.silah.silatrahim.ACTION_DAILY_REMINDER"
    const val REQUEST_CODE_DAILY_REMINDER = 5001

    private const val NOTIFIED_PREFIX = "notified_relatives_"

    const val DEFAULT_REMINDER_HOUR = 19
    const val DEFAULT_REMINDER_MINUTE = 0

    fun calculateNextTriggerTime(
        hour: Int = DEFAULT_REMINDER_HOUR,
        minute: Int = DEFAULT_REMINDER_MINUTE,
        currentTimeMillis: Long = System.currentTimeMillis()
    ): Long {
        val calendar = Calendar.getInstance().apply {
            timeInMillis = currentTimeMillis
            set(Calendar.HOUR_OF_DAY, hour)
            set(Calendar.MINUTE, minute)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }
        if (calendar.timeInMillis <= currentTimeMillis) {
            calendar.add(Calendar.DAY_OF_YEAR, 1)
        }
        return calendar.timeInMillis
    }

    fun scheduleDailyReminder(context: Context) {
        val prefs = runBlocking { UserPreferencesRepository.from(context).getInitialPreferences() }
        if (!prefs.prefNotifyDueRelatives) {
            cancelDailyReminder(context)
            return
        }

        val triggerTime = calculateNextTriggerTime(prefs.reminderHour, prefs.reminderMinute)
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as? AlarmManager ?: return
        val pendingIntent = getAlarmPendingIntent(context)

        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                if (alarmManager.canScheduleExactAlarms()) {
                    AlarmManagerCompat.setExactAndAllowWhileIdle(
                        alarmManager, AlarmManager.RTC_WAKEUP, triggerTime, pendingIntent
                    )
                } else {
                    AlarmManagerCompat.setAndAllowWhileIdle(
                        alarmManager, AlarmManager.RTC_WAKEUP, triggerTime, pendingIntent
                    )
                }
            } else {
                AlarmManagerCompat.setExactAndAllowWhileIdle(
                    alarmManager, AlarmManager.RTC_WAKEUP, triggerTime, pendingIntent
                )
            }
        } catch (_: SecurityException) {
            try {
                AlarmManagerCompat.setAndAllowWhileIdle(
                    alarmManager, AlarmManager.RTC_WAKEUP, triggerTime, pendingIntent
                )
            } catch (ex: Exception) {
                SilaLogger.e("ReminderScheduler", "Failed to schedule alarm fallback", ex)
            }
        } catch (e: Exception) {
            SilaLogger.e("ReminderScheduler", "Failed to schedule daily reminder", e)
        }

        schedulePeriodicWorkFallback(context)
    }

    fun cancelDailyReminder(context: Context) {
        try {
            val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as? AlarmManager ?: return
            alarmManager.cancel(getAlarmPendingIntent(context))
        } catch (e: Exception) {
            SilaLogger.e("ReminderScheduler", "Failed to cancel daily reminder", e)
        }
    }

    private fun getAlarmPendingIntent(context: Context): PendingIntent {
        val intent = Intent(context, AlarmReceiver::class.java).apply {
            action = ACTION_DAILY_REMINDER
        }
        return PendingIntent.getBroadcast(
            context,
            REQUEST_CODE_DAILY_REMINDER,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
    }

    fun schedulePeriodicWorkFallback(context: Context) {
        try {
            val fallbackWork = PeriodicWorkRequestBuilder<PeriodicDueWorker>(4, TimeUnit.HOURS).build()
            WorkManager.getInstance(context).enqueueUniquePeriodicWork(
                "sila_periodic_due_check",
                ExistingPeriodicWorkPolicy.KEEP,
                fallbackWork
            )
        } catch (e: Exception) {
            SilaLogger.e("ReminderScheduler", "Failed to schedule periodic work fallback", e)
        }
    }

    fun wasNotifiedToday(context: Context, relativeId: Int, currentTimeMillis: Long = System.currentTimeMillis()): Boolean {
        val todayKey = getTodayKey(currentTimeMillis)
        return runBlocking { UserPreferencesRepository.from(context).wasNotifiedToday(relativeId, todayKey) }
    }

    fun markNotifiedToday(context: Context, relativeId: Int, currentTimeMillis: Long = System.currentTimeMillis()) {
        val todayKey = getTodayKey(currentTimeMillis)
        runBlocking { UserPreferencesRepository.from(context).markNotifiedToday(relativeId, todayKey) }
    }

    fun addPendingNotifiedRelative(context: Context, relativeId: Int) {
        runBlocking { UserPreferencesRepository.from(context).addPendingNotifiedRelative(relativeId) }
    }

    fun removePendingNotifiedRelative(context: Context, relativeId: Int) {
        runBlocking { UserPreferencesRepository.from(context).removePendingNotifiedRelative(relativeId) }
    }

    fun getPendingNotifiedRelativeIds(context: Context): Set<Int> {
        return runBlocking { UserPreferencesRepository.from(context).getPendingNotifiedRelativeIds() }
    }

    fun clearAllPendingNotifiedRelatives(context: Context) {
        runBlocking { UserPreferencesRepository.from(context).clearAllPendingNotifiedRelatives() }
    }

    fun getTodayKey(currentTimeMillis: Long = System.currentTimeMillis()): String {
        val dateFormat = SimpleDateFormat("yyyy-MM-dd", Locale.US)
        return NOTIFIED_PREFIX + dateFormat.format(Date(currentTimeMillis))
    }

    fun isBatteryOptimizationIgnored(context: Context): Boolean {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            val powerManager = context.getSystemService(Context.POWER_SERVICE) as? PowerManager
            powerManager?.isIgnoringBatteryOptimizations(context.packageName) ?: true
        } else {
            true
        }
    }

    fun createIgnoreBatteryOptimizationIntent(context: Context): Intent {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            Intent(Settings.ACTION_IGNORE_BATTERY_OPTIMIZATION_SETTINGS)
        } else {
            Intent(Settings.ACTION_SETTINGS)
        }
    }
}
