package io.github.omar0o.silah.domain.usecase

import io.github.omar0o.silah.data.model.RelationshipDegree
import javax.inject.Inject

class ClassifyRelationshipUseCase @Inject constructor() {

    operator fun invoke(name: String): RelationshipDegree {
        val lower = name.lowercase()
        return when {
            lower.contains("ماما") || lower.contains("امي") || lower.contains("أمي") ||
                lower.contains("والدتي") || lower.contains("بابا") || lower.contains("ابي") ||
                lower.contains("أبي") || lower.contains("والدي") || lower.contains("جدي") ||
                lower.contains("جدتي") -> RelationshipDegree.PARENTS

            lower.contains("اخي") || lower.contains("أخي") || lower.contains("اختي") ||
                lower.contains("أختي") || lower.contains("شقيقي") || lower.contains("شقيقتي") ->
                RelationshipDegree.SIBLINGS

            lower.contains("عمي") || lower.contains("عمتي") || lower.contains("خالي") ||
                lower.contains("خالتي") || lower.contains("عم") || lower.contains("عمة") ||
                lower.contains("خال") || lower.contains("خالة") -> RelationshipDegree.UNCLES_AUNTS

            else -> RelationshipDegree.OTHER
        }
    }
}
