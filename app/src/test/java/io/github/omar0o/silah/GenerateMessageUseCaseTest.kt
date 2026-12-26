package io.github.omar0o.silah

import io.github.omar0o.silah.core.platform.StringProvider
import io.github.omar0o.silah.data.model.MessageOccasion
import io.github.omar0o.silah.data.model.RelationshipDegree
import io.github.omar0o.silah.data.model.RelativeGender
import io.github.omar0o.silah.domain.usecase.GenerateMessageUseCase
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Pure JVM unit tests for [GenerateMessageUseCase] (Arabic M/F/Unspecified + English).
 */
class GenerateMessageUseCaseTest {

    private val arabicTemplates = mapOf(
        R.string.msg_greeting_parent_male to "والدي الغالي %s",
        R.string.msg_greeting_parent_female to "والدتي الغالية %s",
        R.string.msg_greeting_parent_unspecified to "قرة عيني %s",
        R.string.msg_greeting_sibling_male to "أخي الغالي %s",
        R.string.msg_greeting_sibling_female to "أختي الغالية %s",
        R.string.msg_greeting_sibling_unspecified to "شقيقي %s",
        R.string.msg_greeting_uncle_aunt_male to "عمي/خالي %s",
        R.string.msg_greeting_uncle_aunt_female to "عمتي/خالتي %s",
        R.string.msg_greeting_uncle_aunt_unspecified to "قريبي العزيز %s",
        R.string.msg_greeting_extended_male to "ابن عائلتي %s",
        R.string.msg_greeting_extended_female to "بنت عائلتي %s",
        R.string.msg_greeting_extended_unspecified to "عزيزي %s",
        R.string.msg_greeting_other_male to "الغالي %s",
        R.string.msg_greeting_other_female to "الغالية %s",
        R.string.msg_greeting_other_unspecified to "العزيز %s",
        R.string.msg_friday_male to "جمعة مباركة عليك يا %s",
        R.string.msg_friday_female to "جمعة مباركة عليكِ يا %s",
        R.string.msg_friday_unspecified to "جمعة مباركة عليكم يا %s",
        R.string.msg_eid_male to "كل عام وأنت بخير يا %s",
        R.string.msg_eid_female to "كل عام وأنتِ بخير يا %s",
        R.string.msg_eid_unspecified to "كل عام وأنتم بخير يا %s",
        R.string.msg_checkin_male to "حبيت أطمن عليك يا %s",
        R.string.msg_checkin_female to "حبيت أطمن عليكِ يا %s",
        R.string.msg_checkin_unspecified to "حبيت أطمن عليكم يا %s",
        R.string.msg_recovery_male to "ألف سلامة عليك يا %s",
        R.string.msg_recovery_female to "ألف سلامة عليكِ يا %s",
        R.string.msg_recovery_unspecified to "ألف سلامة عليكم يا %s",
        R.string.msg_general_male to "أتمنى لك يوماً طيباً يا %s",
        R.string.msg_general_female to "أتمنى لكِ يوماً طيباً يا %s",
        R.string.msg_general_unspecified to "أتمنى لكم يوماً طيباً يا %s"
    )

    private val englishTemplates = mapOf(
        R.string.msg_greeting_parent_male to "my dear father %s",
        R.string.msg_greeting_parent_female to "my dear mother %s",
        R.string.msg_greeting_parent_unspecified to "my dear parent %s",
        R.string.msg_greeting_sibling_male to "my dear brother %s",
        R.string.msg_greeting_sibling_female to "my dear sister %s",
        R.string.msg_greeting_sibling_unspecified to "my dear sibling %s",
        R.string.msg_friday_male to "Blessed Friday %s",
        R.string.msg_friday_female to "Blessed Friday %s",
        R.string.msg_friday_unspecified to "Blessed Friday %s",
        R.string.msg_eid_female to "Eid Mubarak %s",
        R.string.msg_checkin_male to "Checking in on you %s"
    )

    private fun providerFor(map: Map<Int, String>) = object : StringProvider {
        override fun getString(resId: Int, vararg formatArgs: Any): String {
            val pattern = errorIfMissing(resId, map[resId])
            return if (formatArgs.isEmpty()) pattern else pattern.format(*formatArgs)
        }
    }

    private fun errorIfMissing(resId: Int, value: String?): String =
        value ?: error("Missing fake string resource for id $resId")

    @Test
    fun `arabic message adapts phrasing for male, female, and unspecified`() {
        val useCase = GenerateMessageUseCase(providerFor(arabicTemplates))

        val maleBrother = useCase("أحمد", RelationshipDegree.SIBLINGS, MessageOccasion.FRIDAY, RelativeGender.MALE)
        assertTrue(maleBrother.contains("أخي الغالي أحمد"))
        assertTrue(maleBrother.contains("عليك يا"))

        val femaleSister = useCase("مريم", RelationshipDegree.SIBLINGS, MessageOccasion.FRIDAY, RelativeGender.FEMALE)
        assertTrue(femaleSister.contains("أختي الغالية مريم"))
        assertTrue(femaleSister.contains("عليكِ يا"))

        val unspecifiedParent = useCase("الأسرة", RelationshipDegree.PARENTS, MessageOccasion.EID, RelativeGender.UNSPECIFIED)
        assertTrue(unspecifiedParent.contains("قرة عيني الأسرة"))
        assertTrue(unspecifiedParent.contains("وأنتم بخير"))

        val femaleAunt = useCase("منى", RelationshipDegree.UNCLES_AUNTS, MessageOccasion.RECOVERY_DUA, RelativeGender.FEMALE)
        assertTrue(femaleAunt.contains("عمتي/خالتي منى"))
        assertTrue(femaleAunt.contains("سلامة عليكِ"))
    }

    @Test
    fun `english message uses localized degree and occasion templates`() {
        val useCase = GenerateMessageUseCase(providerFor(englishTemplates))

        val motherEid = useCase("Amina", RelationshipDegree.PARENTS, MessageOccasion.EID, RelativeGender.FEMALE)
        assertTrue(motherEid.contains("Eid Mubarak"))
        assertTrue(motherEid.contains("my dear mother Amina"))

        val brotherCheckIn = useCase("Omar", RelationshipDegree.SIBLINGS, MessageOccasion.CHECK_IN, RelativeGender.MALE)
        assertTrue(brotherCheckIn.contains("Checking in on you"))
        assertTrue(brotherCheckIn.contains("my dear brother Omar"))
    }
}
