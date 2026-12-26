package io.github.omar0o.silah.data

import androidx.room.withTransaction
import io.github.omar0o.silah.data.model.CommunicationType
import kotlinx.coroutines.flow.Flow

data class UndoableCommunication(
    val logId: Int,
    val relativeId: Int,
    val previousLastContactDate: Long
)

open class RelativeRepository(
    val relativeDao: RelativeDao,
    val communicationLogDao: CommunicationLogDao,
    val quickTemplateDao: QuickTemplateDao,
    val familyMemoryDao: FamilyMemoryDao,
    private val runInTransaction: suspend (block: suspend () -> Unit) -> Unit = { it() }
) {
    constructor(
        database: AppDatabase,
        relativeDao: RelativeDao = database.relativeDao(),
        communicationLogDao: CommunicationLogDao = database.communicationLogDao(),
        quickTemplateDao: QuickTemplateDao = database.quickTemplateDao(),
        familyMemoryDao: FamilyMemoryDao = database.familyMemoryDao()
    ) : this(
        relativeDao = relativeDao,
        communicationLogDao = communicationLogDao,
        quickTemplateDao = quickTemplateDao,
        familyMemoryDao = familyMemoryDao,
        runInTransaction = { block -> database.withTransaction { block() } }
    )

    val allRelatives: Flow<List<Relative>> = relativeDao.getAllRelatives()
    val allLogs: Flow<List<CommunicationLog>> = communicationLogDao.getAllLogs()
    val allTemplates: Flow<List<QuickTemplate>> = quickTemplateDao.getAllTemplates()
    val allMemories: Flow<List<FamilyMemory>> = familyMemoryDao.getAllMemories()

    suspend fun getAllRelativesOnce(): List<Relative> = relativeDao.getAllRelativesOnce()

    suspend fun getAllLogsOnce(): List<CommunicationLog> = communicationLogDao.getAllLogsOnce()

    suspend fun getRelativeById(id: Int): Relative? = relativeDao.getRelativeById(id)

    suspend fun insertRelative(relative: Relative): Long = relativeDao.insertRelative(relative)

    suspend fun updateRelative(relative: Relative) = relativeDao.updateRelative(relative)

    suspend fun deleteRelative(relative: Relative) {
        // ON DELETE CASCADE handles communication_logs and family_memories in Room v5;
        // explicit DAO calls are no-ops when cascade already fired and keep fakes consistent.
        runInTransaction {
            relativeDao.deleteRelative(relative)
            communicationLogDao.deleteLogsForRelative(relative.id)
            familyMemoryDao.deleteMemoriesForRelative(relative.id)
        }
    }

    fun getLogsForRelative(relativeId: Int): Flow<List<CommunicationLog>> =
        communicationLogDao.getLogsForRelative(relativeId)

    fun getMemoriesForRelative(relativeId: Int): Flow<List<FamilyMemory>> =
        familyMemoryDao.getMemoriesForRelative(relativeId)

    suspend fun insertMemory(memory: FamilyMemory) = familyMemoryDao.insertMemory(memory)

    suspend fun deleteMemory(memory: FamilyMemory) = familyMemoryDao.deleteMemory(memory)

    suspend fun insertLog(log: CommunicationLog): UndoableCommunication? {
        var undoToken: UndoableCommunication? = null
        runInTransaction {
            val relative = relativeDao.getRelativeById(log.relativeId)
            val previousDate = relative?.lastContactDate ?: 0L
            val logId = communicationLogDao.insertLog(log).toInt()
            if (relative != null) {
                val maxTimestamp = maxOf(relative.lastContactDate, log.timestamp)
                relativeDao.updateLastContactDate(relative.id, maxTimestamp)
                undoToken = UndoableCommunication(
                    logId = logId,
                    relativeId = relative.id,
                    previousLastContactDate = previousDate
                )
            }
        }
        return undoToken
    }

    suspend fun recordCommunication(
        relativeId: Int,
        type: CommunicationType,
        notes: String = "",
        timestamp: Long = System.currentTimeMillis()
    ): UndoableCommunication? = insertLog(
        CommunicationLog(
            relativeId = relativeId,
            type = type,
            timestamp = timestamp,
            notes = notes
        )
    )

    suspend fun undoCommunication(token: UndoableCommunication) {
        runInTransaction {
            communicationLogDao.deleteLogById(token.logId)
            relativeDao.updateLastContactDate(token.relativeId, token.previousLastContactDate)
        }
    }

    suspend fun existsLogAt(relativeId: Int, timestamp: Long): Boolean =
        communicationLogDao.existsLogAt(relativeId, timestamp) > 0

    suspend fun insertTemplate(template: QuickTemplate) = quickTemplateDao.insertTemplate(template)

    suspend fun deleteTemplate(template: QuickTemplate) = quickTemplateDao.deleteTemplate(template)
}
