package io.github.omar0o.silah.data

import androidx.room.TypeConverter
import io.github.omar0o.silah.data.model.CommunicationType
import io.github.omar0o.silah.data.model.RelationshipDegree
import io.github.omar0o.silah.data.model.RelativeGender
import io.github.omar0o.silah.data.model.TemplateCategory

class SilahTypeConverters {

    @TypeConverter
    fun fromRelationshipDegree(value: RelationshipDegree): String = value.name

    @TypeConverter
    fun toRelationshipDegree(value: String?): RelationshipDegree =
        RelationshipDegree.fromLegacy(value)

    @TypeConverter
    fun fromCommunicationType(value: CommunicationType): String = value.name

    @TypeConverter
    fun toCommunicationType(value: String?): CommunicationType =
        CommunicationType.fromLegacy(value)

    @TypeConverter
    fun fromTemplateCategory(value: TemplateCategory): String = value.name

    @TypeConverter
    fun toTemplateCategory(value: String?): TemplateCategory =
        TemplateCategory.fromLegacy(value)

    @TypeConverter
    fun fromRelativeGender(value: RelativeGender): String = value.name

    @TypeConverter
    fun toRelativeGender(value: String?): RelativeGender =
        RelativeGender.fromLegacy(value)
}
