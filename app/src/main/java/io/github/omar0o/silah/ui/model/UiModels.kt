package io.github.omar0o.silah.ui.model

import androidx.compose.runtime.Immutable
import io.github.omar0o.silah.data.CommunicationLog
import io.github.omar0o.silah.data.FamilyMemory
import io.github.omar0o.silah.data.Relative
import io.github.omar0o.silah.data.model.CommunicationType
import io.github.omar0o.silah.data.model.RelationshipDegree
import io.github.omar0o.silah.data.model.RelativeGender
import io.github.omar0o.silah.data.model.RelativeStatus

@Immutable
data class RelativeUiModel(
    val id: Int,
    val name: String,
    val phone: String,
    val relationshipDegree: RelationshipDegree,
    val lastContactDate: Long,
    val contactIntervalDays: Int,
    val notes: String,
    val photoUri: String?,
    val gender: RelativeGender,
    val status: RelativeStatus
)

@Immutable
data class CommunicationLogUiModel(
    val id: Int,
    val relativeId: Int,
    val type: CommunicationType,
    val timestamp: Long,
    val notes: String
)

@Immutable
data class FamilyMemoryUiModel(
    val id: Int,
    val relativeId: Int,
    val relativeName: String,
    val title: String,
    val description: String,
    val imagePath: String?,
    val timestamp: Long
)

fun Relative.toUiModel(status: RelativeStatus): RelativeUiModel = RelativeUiModel(
    id = id,
    name = name,
    phone = phone,
    relationshipDegree = relationshipDegree,
    lastContactDate = lastContactDate,
    contactIntervalDays = contactIntervalDays,
    notes = notes,
    photoUri = photoUri,
    gender = gender,
    status = status
)

fun CommunicationLog.toUiModel(): CommunicationLogUiModel = CommunicationLogUiModel(
    id = id,
    relativeId = relativeId,
    type = type,
    timestamp = timestamp,
    notes = notes
)

fun FamilyMemory.toUiModel(): FamilyMemoryUiModel = FamilyMemoryUiModel(
    id = id,
    relativeId = relativeId,
    relativeName = relativeName,
    title = title,
    description = description,
    imagePath = imagePath,
    timestamp = timestamp
)
