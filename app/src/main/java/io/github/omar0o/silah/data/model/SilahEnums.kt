package io.github.omar0o.silah.data.model

/**
 * Pure Kotlin domain enums for Silah (zero Compose or Android framework dependencies).
 */
enum class RelationshipDegree(
    val priority: Int,
    val defaultIntervalDays: Int
) {
    PARENTS(priority = 1, defaultIntervalDays = 3),
    SIBLINGS(priority = 2, defaultIntervalDays = 7),
    UNCLES_AUNTS(priority = 3, defaultIntervalDays = 14),
    EXTENDED_FAMILY(priority = 4, defaultIntervalDays = 21),
    OTHER(priority = 5, defaultIntervalDays = 30);

    fun displayLabel(lang: String = "ar"): String = if (lang == "en") {
        when (this) {
            PARENTS -> "Parents"
            SIBLINGS -> "Siblings"
            UNCLES_AUNTS -> "Uncles & Aunts"
            EXTENDED_FAMILY -> "Extended Family"
            OTHER -> "Other Relatives"
        }
    } else {
        when (this) {
            PARENTS -> "الوالدان"
            SIBLINGS -> "الأشقاء"
            UNCLES_AUNTS -> "الأعمام والأخوال"
            EXTENDED_FAMILY -> "العائلة الممتدة"
            OTHER -> "أقارب آخرون"
        }
    }

    companion object {
        fun fromLegacy(raw: String?): RelationshipDegree {
            val value = raw?.trim()?.takeIf { it.isNotEmpty() } ?: return OTHER
            entries.firstOrNull { it.name.equals(value, ignoreCase = true) }?.let { return it }

            val lower = value.lowercase()
            return when {
                lower in setOf(
                    "والدان", "الوالدان", "أب", "اب", "أم", "ام", "والد", "والدة", "جد", "جدة",
                    "father", "mother", "parents", "parent", "grandfather", "grandmother", "بابا", "ماما"
                ) -> PARENTS

                lower in setOf(
                    "أشقاء", "الأشقاء", "اشقاء", "أخ", "اخ", "أخت", "اخت", "شقيق", "شقيقة",
                    "siblings", "sibling", "brother", "sister"
                ) -> SIBLINGS

                lower in setOf(
                    "أعمام/أخوال", "الأعمام والأخوال", "اعمام/اخوال", "عم", "عمة", "خال", "خالة",
                    "عمي", "عمتي", "خالي", "خالتي",
                    "uncles/aunts", "uncles & aunts", "uncle", "aunt"
                ) -> UNCLES_AUNTS

                lower in setOf(
                    "العائلة الممتدة", "extended family", "cousin", "ابن عم", "ابنة عم", "ابن خال", "ابنة خال"
                ) -> EXTENDED_FAMILY

                else -> OTHER
            }
        }
    }
}

enum class CommunicationType {
    CALL,
    WHATSAPP,
    MESSAGE,
    VISIT,
    GIFT,
    OTHER;

    fun displayLabel(lang: String = "ar"): String = if (lang == "en") {
        when (this) {
            CALL -> "Call"
            WHATSAPP -> "WhatsApp"
            MESSAGE -> "Message"
            VISIT -> "Visit"
            GIFT -> "Gift"
            OTHER -> "Other"
        }
    } else {
        when (this) {
            CALL -> "مكالمة"
            WHATSAPP -> "واتساب"
            MESSAGE -> "رسالة"
            VISIT -> "زيارة"
            GIFT -> "هدية"
            OTHER -> "تواصل"
        }
    }

    companion object {
        fun fromLegacy(raw: String?): CommunicationType {
            val value = raw?.trim()?.takeIf { it.isNotEmpty() } ?: return OTHER
            entries.firstOrNull { it.name.equals(value, ignoreCase = true) }?.let { return it }

            val lower = value.lowercase()
            return when {
                lower.contains("واتساب") || lower.contains("whatsapp") -> WHATSAPP
                lower.contains("اتصال") || lower.contains("مكالمة") || lower.contains("واردة") ||
                    lower.contains("صادرة") || lower.contains("call") -> CALL
                lower.contains("رسالة") || lower.contains("message") || lower.contains("sms") -> MESSAGE
                lower.contains("زيارة") || lower.contains("visit") -> VISIT
                lower.contains("هدية") || lower.contains("gift") -> GIFT
                else -> OTHER
            }
        }
    }
}

enum class TemplateCategory {
    FRIDAY,
    CHECK_IN,
    EID_OCCASIONS,
    DUA_RECOVERY,
    GRATITUDE,
    OTHER;

    fun displayLabel(lang: String = "ar"): String = if (lang == "en") {
        when (this) {
            FRIDAY -> "Friday"
            CHECK_IN -> "Check-in"
            EID_OCCASIONS -> "Eid & Occasions"
            DUA_RECOVERY -> "Dua & Recovery"
            GRATITUDE -> "Gratitude"
            OTHER -> "Other"
        }
    } else {
        when (this) {
            FRIDAY -> "يوم الجمعة"
            CHECK_IN -> "اطمئنان"
            EID_OCCASIONS -> "أعياد ومناسبات"
            DUA_RECOVERY -> "دعاء وعيادة"
            GRATITUDE -> "شكر وتقدير"
            OTHER -> "أخرى"
        }
    }

    companion object {
        fun fromLegacy(raw: String?): TemplateCategory {
            val value = raw?.trim()?.takeIf { it.isNotEmpty() } ?: return OTHER
            entries.firstOrNull { it.name.equals(value, ignoreCase = true) }?.let { return it }

            val lower = value.lowercase()
            return when {
                lower.contains("جمعة") || lower.contains("friday") -> FRIDAY
                lower.contains("سؤال") || lower.contains("اطمئنان") || lower.contains("check") -> CHECK_IN
                lower.contains("عيد") || lower.contains("مناسب") || lower.contains("تهنئ") || lower.contains("eid") -> EID_OCCASIONS
                lower.contains("شفاء") || lower.contains("دعاء") || lower.contains("عيادة") || lower.contains("recovery") -> DUA_RECOVERY
                lower.contains("شكر") || lower.contains("تقدير") || lower.contains("gratitude") -> GRATITUDE
                else -> OTHER
            }
        }
    }
}

enum class RelativeGender {
    MALE,
    FEMALE,
    UNSPECIFIED;

    companion object {
        fun fromLegacy(raw: String?): RelativeGender {
            val value = raw?.trim()?.takeIf { it.isNotEmpty() } ?: return UNSPECIFIED
            entries.firstOrNull { it.name.equals(value, ignoreCase = true) }?.let { return it }
            return when (value.lowercase()) {
                "ذكر", "m", "male" -> MALE
                "أنثى", "انثى", "f", "female" -> FEMALE
                else -> UNSPECIFIED
            }
        }
    }
}

enum class MessageOccasion {
    FRIDAY,
    EID,
    CHECK_IN,
    RECOVERY_DUA,
    GENERAL;

    companion object {
        fun fromLegacy(raw: String?): MessageOccasion {
            val value = raw?.trim()?.takeIf { it.isNotEmpty() } ?: return GENERAL
            entries.firstOrNull { it.name.equals(value, ignoreCase = true) }?.let { return it }

            val lower = value.lowercase()
            return when {
                lower.contains("جمعة") || lower.contains("friday") -> FRIDAY
                lower.contains("عيد") || lower.contains("eid") -> EID
                lower.contains("سؤال") || lower.contains("أحوال") || lower.contains("اطمئن") || lower.contains("check") -> CHECK_IN
                lower.contains("شفاء") || lower.contains("دعاء") || lower.contains("recovery") || lower.contains("dua") -> RECOVERY_DUA
                else -> GENERAL
            }
        }
    }
}
