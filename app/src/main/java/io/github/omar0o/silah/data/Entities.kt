package io.github.omar0o.silah.data

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import io.github.omar0o.silah.data.model.CommunicationType
import io.github.omar0o.silah.data.model.RelationshipDegree
import io.github.omar0o.silah.data.model.RelativeGender
import io.github.omar0o.silah.data.model.TemplateCategory

@Entity(tableName = "relatives")
data class Relative(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val name: String,
    val phone: String,
    val relationshipDegree: RelationshipDegree,
    val lastContactDate: Long = 0,
    val contactIntervalDays: Int = 14,
    val notes: String = "",
    val photoUri: String? = null,
    val gender: RelativeGender = RelativeGender.UNSPECIFIED
)

@Entity(
    tableName = "communication_logs",
    foreignKeys = [
        ForeignKey(
            entity = Relative::class,
            parentColumns = ["id"],
            childColumns = ["relativeId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index(value = ["relativeId"])]
)
data class CommunicationLog(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val relativeId: Int,
    val type: CommunicationType,
    val timestamp: Long = System.currentTimeMillis(),
    val notes: String = ""
)

@Entity(tableName = "quick_templates")
data class QuickTemplate(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val title: String,
    val content: String,
    val category: TemplateCategory
)

@Entity(
    tableName = "family_memories",
    foreignKeys = [
        ForeignKey(
            entity = Relative::class,
            parentColumns = ["id"],
            childColumns = ["relativeId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index(value = ["relativeId"])]
)
data class FamilyMemory(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val relativeId: Int,
    val relativeName: String,
    val title: String,
    val description: String,
    val imagePath: String? = null,
    val timestamp: Long = System.currentTimeMillis()
)
