package io.github.omar0o.silah.core.platform

import android.content.Context
import android.net.Uri
import android.provider.ContactsContract
import androidx.annotation.StringRes
import dagger.hilt.android.qualifiers.ApplicationContext
import io.github.omar0o.silah.data.CallLogManager
import io.github.omar0o.silah.data.Relative
import io.github.omar0o.silah.data.model.DeviceContact
import io.github.omar0o.silah.domain.usecase.ManageRemindersUseCase
import io.github.omar0o.silah.widget.SilaAppWidgetProvider
import io.github.omar0o.silah.work.ReminderScheduler
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream
import javax.inject.Inject
import javax.inject.Singleton

interface StringProvider {
    fun getString(@StringRes resId: Int, vararg formatArgs: Any): String
}

interface WidgetUpdater {
    fun refreshWidgets()
}

interface DailyReminderManager {
    fun scheduleReminderForRelative(relative: Relative)
    fun cancelReminderForRelative(relativeId: Int)
    fun setupDueNotificationsWorker()
    fun scheduleDailyReminder()
    fun cancelDailyReminder()
}

interface UserPhotoStorage {
    suspend fun saveUserPhoto(uri: Uri): Pair<String, Long>?
    suspend fun deleteUserPhoto(currentPath: String?)
}

interface DeviceContactReader {
    suspend fun readContacts(): List<DeviceContact>
}

@Singleton
class ContextStringProvider @Inject constructor(
    @param:ApplicationContext private val context: Context
) : StringProvider {
    override fun getString(@StringRes resId: Int, vararg formatArgs: Any): String {
        return if (formatArgs.isEmpty()) {
            context.getString(resId)
        } else {
            context.getString(resId, *formatArgs)
        }
    }
}

@Singleton
class AndroidWidgetUpdater @Inject constructor(
    @param:ApplicationContext private val context: Context
) : WidgetUpdater {
    override fun refreshWidgets() {
        SilaAppWidgetProvider.triggerWidgetUpdate(context)
    }
}

@Singleton
class AndroidDailyReminderManager @Inject constructor(
    @param:ApplicationContext private val context: Context,
    private val manageRemindersUseCase: ManageRemindersUseCase
) : DailyReminderManager {
    override fun scheduleReminderForRelative(relative: Relative) {
        manageRemindersUseCase.scheduleReminderForRelative(relative)
    }

    override fun cancelReminderForRelative(relativeId: Int) {
        manageRemindersUseCase.cancelReminderForRelative(relativeId)
    }

    override fun setupDueNotificationsWorker() {
        manageRemindersUseCase.setupDueNotificationsWorker()
    }

    override fun scheduleDailyReminder() {
        ReminderScheduler.scheduleDailyReminder(context)
    }

    override fun cancelDailyReminder() {
        ReminderScheduler.cancelDailyReminder(context)
    }
}

@Singleton
class AndroidUserPhotoStorage @Inject constructor(
    @param:ApplicationContext private val context: Context
) : UserPhotoStorage {
    override suspend fun saveUserPhoto(uri: Uri): Pair<String, Long>? = withContext(Dispatchers.IO) {
        val inputStream = context.contentResolver.openInputStream(uri) ?: return@withContext null
        val file = File(context.filesDir, "user_photo_${System.currentTimeMillis()}.jpg")
        FileOutputStream(file).use { output ->
            inputStream.use { input ->
                input.copyTo(output)
            }
        }
        file.absolutePath to System.currentTimeMillis()
    }

    override suspend fun deleteUserPhoto(currentPath: String?) = withContext(Dispatchers.IO) {
        if (!currentPath.isNullOrBlank()) {
            val file = File(currentPath)
            if (file.exists()) file.delete()
        }
        val legacy = File(context.filesDir, "custom_avatar.jpg")
        if (legacy.exists()) legacy.delete()
    }
}

@Singleton
class AndroidDeviceContactReader @Inject constructor(
    @param:ApplicationContext private val context: Context
) : DeviceContactReader {
    override suspend fun readContacts(): List<DeviceContact> = withContext(Dispatchers.IO) {
        val contactsList = mutableListOf<DeviceContact>()
        val uri = ContactsContract.CommonDataKinds.Phone.CONTENT_URI
        val projection = arrayOf(
            ContactsContract.CommonDataKinds.Phone.DISPLAY_NAME,
            ContactsContract.CommonDataKinds.Phone.NUMBER,
            ContactsContract.CommonDataKinds.Phone.PHOTO_URI
        )
        try {
            context.contentResolver.query(uri, projection, null, null, null)?.use { cursor ->
                val nameIndex = cursor.getColumnIndex(ContactsContract.CommonDataKinds.Phone.DISPLAY_NAME)
                val numberIndex = cursor.getColumnIndex(ContactsContract.CommonDataKinds.Phone.NUMBER)
                val photoUriIndex = cursor.getColumnIndex(ContactsContract.CommonDataKinds.Phone.PHOTO_URI)
                while (cursor.moveToNext()) {
                    if (nameIndex != -1 && numberIndex != -1) {
                        val name = cursor.getString(nameIndex)?.trim() ?: ""
                        val number = cursor.getString(numberIndex)?.trim() ?: ""
                        val photoUri = if (photoUriIndex != -1) cursor.getString(photoUriIndex) else null
                        if (name.isNotEmpty() && number.isNotEmpty()) {
                            contactsList.add(DeviceContact(name = name, phone = number, isGoogle = false, photoUri = photoUri))
                        }
                    }
                }
            }
        } catch (_: SecurityException) {
            // Expected when no broad contacts permission is granted; app relies on Native Contact Picker.
        } catch (_: Exception) {
            // Return whatever contacts were safely collected.
        }
        contactsList
            .distinctBy { CallLogManager.normalizePhoneNumber(it.phone).ifEmpty { it.phone } }
            .sortedBy { it.name }
    }
}
