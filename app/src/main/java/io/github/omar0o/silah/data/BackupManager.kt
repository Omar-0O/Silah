package io.github.omar0o.silah.data

import android.content.Context
import android.net.Uri
import io.github.omar0o.silah.data.model.CommunicationType
import io.github.omar0o.silah.data.model.RelationshipDegree
import io.github.omar0o.silah.data.model.RelativeGender
import io.github.omar0o.silah.data.model.TemplateCategory
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/**
 * BackupManager — handles full data export/import as a portable JSON file via Android SAF.
 * Supports importing both legacy v2 backups (Arabic strings) and v3 backups (enum names + gender).
 */
object BackupManager {

    private const val BACKUP_VERSION = 2

    data class BackupResult(
        val success: Boolean,
        val message: String,
        val relativesCount: Int = 0,
        val logsCount: Int = 0
    )

    suspend fun exportToUri(
        context: Context,
        uri: Uri,
        relatives: List<Relative>,
        logs: List<CommunicationLog>,
        templates: List<QuickTemplate>
    ): BackupResult = withContext(Dispatchers.IO) {
        try {
            val jsonString = buildBackupJson(relatives, logs, templates)
            context.contentResolver.openOutputStream(uri)?.use { outputStream ->
                outputStream.write(jsonString.toByteArray(Charsets.UTF_8))
                outputStream.flush()
            } ?: return@withContext BackupResult(false, "تعذّر فتح ملف الحفظ")

            BackupResult(
                success = true,
                message = "تم تصدير ${relatives.size} قريب و${logs.size} سجل تواصل بنجاح ✅",
                relativesCount = relatives.size,
                logsCount = logs.size
            )
        } catch (e: Exception) {
            BackupResult(false, "خطأ في التصدير: ${e.localizedMessage}")
        }
    }

    internal fun buildBackupJson(
        relatives: List<Relative>,
        logs: List<CommunicationLog>,
        templates: List<QuickTemplate>
    ): String {
        val root = JSONObject().apply {
            put("backupVersion", BACKUP_VERSION)
            put("appName", "صِلَة")
            put("exportedAt", System.currentTimeMillis())
            put("exportedAtReadable", SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.forLanguageTag("ar")).format(Date()))

            put("relatives", JSONArray().apply {
                relatives.forEach { r ->
                    put(JSONObject().apply {
                        put("id", r.id)
                        put("name", r.name)
                        put("phone", r.phone)
                        put("relationshipDegree", r.relationshipDegree.name)
                        put("gender", r.gender.name)
                        put("lastContactDate", r.lastContactDate)
                        put("contactIntervalDays", r.contactIntervalDays)
                        put("notes", r.notes)
                    })
                }
            })

            put("communicationLogs", JSONArray().apply {
                logs.forEach { l ->
                    put(JSONObject().apply {
                        put("id", l.id)
                        put("relativeId", l.relativeId)
                        put("type", l.type.name)
                        put("timestamp", l.timestamp)
                        put("notes", l.notes)
                    })
                }
            })

            put("quickTemplates", JSONArray().apply {
                templates.forEach { t ->
                    put(JSONObject().apply {
                        put("id", t.id)
                        put("title", t.title)
                        put("content", t.content)
                        put("category", t.category.name)
                    })
                }
            })
        }
        return root.toString(2)
    }

    suspend fun importFromUri(
        context: Context,
        uri: Uri,
        relativeDao: RelativeDao,
        communicationLogDao: CommunicationLogDao,
        quickTemplateDao: QuickTemplateDao,
        onConflict: ImportConflictStrategy = ImportConflictStrategy.MERGE_NEW_ONLY
    ): BackupResult = withContext(Dispatchers.IO) {
        try {
            val jsonString = context.contentResolver.openInputStream(uri)?.use { inputStream ->
                inputStream.bufferedReader(Charsets.UTF_8).readText()
            } ?: return@withContext BackupResult(false, "تعذّر قراءة ملف النسخة الاحتياطية")

            val root = JSONObject(jsonString)

            if (!root.has("relatives") || !root.has("backupVersion")) {
                return@withContext BackupResult(false, "الملف المختار ليس نسخة احتياطية صالحة من تطبيق صِلَة")
            }

            var importedRelatives = 0
            var importedLogs = 0

            val relativesArray = root.getJSONArray("relatives")
            val existingRelatives = relativeDao.getAllRelativesOnce()
            val existingPhones = existingRelatives.map { it.phone }.toSet()
            val oldToNewIdMap = mutableMapOf<Int, Int>()

            for (i in 0 until relativesArray.length()) {
                val obj = relativesArray.getJSONObject(i)
                val oldId = obj.optInt("id", -1)
                val phone = obj.getString("phone")

                val shouldImport = when (onConflict) {
                    ImportConflictStrategy.MERGE_NEW_ONLY -> phone !in existingPhones
                    ImportConflictStrategy.REPLACE_ALL -> true
                }

                if (shouldImport) {
                    val newId = relativeDao.insertRelative(
                        Relative(
                            name = obj.getString("name"),
                            phone = phone,
                            relationshipDegree = RelationshipDegree.fromLegacy(obj.optString("relationshipDegree")),
                            gender = RelativeGender.fromLegacy(obj.optString("gender")),
                            lastContactDate = obj.optLong("lastContactDate", 0L),
                            contactIntervalDays = obj.optInt("contactIntervalDays", 14),
                            notes = obj.optString("notes", "")
                        )
                    )
                    if (oldId != -1) {
                        oldToNewIdMap[oldId] = newId.toInt()
                    }
                    importedRelatives++
                } else {
                    val existing = existingRelatives.firstOrNull { it.phone == phone }
                    if (existing != null && oldId != -1) {
                        oldToNewIdMap[oldId] = existing.id
                    }
                }
            }

            val logsArray = root.optJSONArray("communicationLogs") ?: JSONArray()
            for (i in 0 until logsArray.length()) {
                val obj = logsArray.getJSONObject(i)
                val oldRelId = obj.getInt("relativeId")
                val targetRelId = oldToNewIdMap[oldRelId] ?: continue
                communicationLogDao.insertLog(
                    CommunicationLog(
                        relativeId = targetRelId,
                        type = CommunicationType.fromLegacy(obj.optString("type")),
                        timestamp = obj.getLong("timestamp"),
                        notes = obj.optString("notes", "")
                    )
                )
                importedLogs++
            }

            val templatesArray = root.optJSONArray("quickTemplates") ?: JSONArray()
            if (templatesArray.length() > 0 && onConflict == ImportConflictStrategy.REPLACE_ALL) {
                val importedTemplates = mutableListOf<QuickTemplate>()
                for (i in 0 until templatesArray.length()) {
                    val obj = templatesArray.getJSONObject(i)
                    importedTemplates.add(
                        QuickTemplate(
                            title = obj.getString("title"),
                            content = obj.getString("content"),
                            category = TemplateCategory.fromLegacy(obj.optString("category"))
                        )
                    )
                }
                quickTemplateDao.insertTemplates(importedTemplates)
            }

            BackupResult(
                success = true,
                message = "✅ تمت الاستعادة بنجاح!\nتم إضافة $importedRelatives قريب و$importedLogs سجل جديد",
                relativesCount = importedRelatives,
                logsCount = importedLogs
            )
        } catch (e: Exception) {
            BackupResult(false, "خطأ في استعادة البيانات: ${e.localizedMessage}")
        }
    }

    enum class ImportConflictStrategy {
        MERGE_NEW_ONLY,
        REPLACE_ALL
    }

    fun suggestedFileName(): String {
        val date = SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date())
        return "silah_backup_$date.json"
    }
}
