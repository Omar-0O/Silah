package io.github.omar0o.silah.domain.usecase

import io.github.omar0o.silah.R
import io.github.omar0o.silah.core.platform.StringProvider
import io.github.omar0o.silah.data.model.MessageOccasion
import io.github.omar0o.silah.data.model.RelationshipDegree
import io.github.omar0o.silah.data.model.RelativeGender
import javax.inject.Inject

/**
 * Generates warm, localized, gender-aware messages with zero hardcoded copy in Kotlin.
 */
class GenerateMessageUseCase @Inject constructor(
    private val stringProvider: StringProvider
) {

    operator fun invoke(
        relativeName: String,
        relationshipDegree: RelationshipDegree,
        occasion: MessageOccasion,
        gender: RelativeGender = RelativeGender.UNSPECIFIED
    ): String {
        val greetingRes = when (relationshipDegree) {
            RelationshipDegree.PARENTS -> when (gender) {
                RelativeGender.MALE -> R.string.msg_greeting_parent_male
                RelativeGender.FEMALE -> R.string.msg_greeting_parent_female
                RelativeGender.UNSPECIFIED -> R.string.msg_greeting_parent_unspecified
            }
            RelationshipDegree.SIBLINGS -> when (gender) {
                RelativeGender.MALE -> R.string.msg_greeting_sibling_male
                RelativeGender.FEMALE -> R.string.msg_greeting_sibling_female
                RelativeGender.UNSPECIFIED -> R.string.msg_greeting_sibling_unspecified
            }
            RelationshipDegree.UNCLES_AUNTS -> when (gender) {
                RelativeGender.MALE -> R.string.msg_greeting_uncle_aunt_male
                RelativeGender.FEMALE -> R.string.msg_greeting_uncle_aunt_female
                RelativeGender.UNSPECIFIED -> R.string.msg_greeting_uncle_aunt_unspecified
            }
            RelationshipDegree.EXTENDED_FAMILY -> when (gender) {
                RelativeGender.MALE -> R.string.msg_greeting_extended_male
                RelativeGender.FEMALE -> R.string.msg_greeting_extended_female
                RelativeGender.UNSPECIFIED -> R.string.msg_greeting_extended_unspecified
            }
            RelationshipDegree.OTHER -> when (gender) {
                RelativeGender.MALE -> R.string.msg_greeting_other_male
                RelativeGender.FEMALE -> R.string.msg_greeting_other_female
                RelativeGender.UNSPECIFIED -> R.string.msg_greeting_other_unspecified
            }
        }

        val greeting = stringProvider.getString(greetingRes, relativeName.trim())

        val templateRes = when (occasion) {
            MessageOccasion.FRIDAY -> when (gender) {
                RelativeGender.MALE -> R.string.msg_friday_male
                RelativeGender.FEMALE -> R.string.msg_friday_female
                RelativeGender.UNSPECIFIED -> R.string.msg_friday_unspecified
            }
            MessageOccasion.EID -> when (gender) {
                RelativeGender.MALE -> R.string.msg_eid_male
                RelativeGender.FEMALE -> R.string.msg_eid_female
                RelativeGender.UNSPECIFIED -> R.string.msg_eid_unspecified
            }
            MessageOccasion.CHECK_IN -> when (gender) {
                RelativeGender.MALE -> R.string.msg_checkin_male
                RelativeGender.FEMALE -> R.string.msg_checkin_female
                RelativeGender.UNSPECIFIED -> R.string.msg_checkin_unspecified
            }
            MessageOccasion.RECOVERY_DUA -> when (gender) {
                RelativeGender.MALE -> R.string.msg_recovery_male
                RelativeGender.FEMALE -> R.string.msg_recovery_female
                RelativeGender.UNSPECIFIED -> R.string.msg_recovery_unspecified
            }
            MessageOccasion.GENERAL -> when (gender) {
                RelativeGender.MALE -> R.string.msg_general_male
                RelativeGender.FEMALE -> R.string.msg_general_female
                RelativeGender.UNSPECIFIED -> R.string.msg_general_unspecified
            }
        }

        return stringProvider.getString(templateRes, greeting)
    }
}
