package io.github.omar0o.silah.domain.usecase

import io.github.omar0o.silah.data.Relative
import io.github.omar0o.silah.data.model.RelationshipDegree
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import javax.inject.Inject

class GetFilteredRelativesUseCase @Inject constructor() {

    operator fun invoke(
        relatives: Flow<List<Relative>>,
        query: String,
        degreeFilter: RelationshipDegree?
    ): Flow<List<Relative>> {
        return relatives.map { list ->
            filterAndSort(list, query, degreeFilter)
        }
    }

    operator fun invoke(
        relatives: Flow<List<Relative>>,
        query: Flow<String>,
        degreeFilter: Flow<RelationshipDegree?>
    ): Flow<List<Relative>> {
        return combine(relatives, query, degreeFilter) { list, q, degree ->
            filterAndSort(list, q, degree)
        }
    }

    fun filterAndSort(
        relativesList: List<Relative>,
        query: String,
        degreeFilter: RelationshipDegree? = null
    ): List<Relative> {
        val cleanQuery = query.trim()
        return relativesList.filter { relative ->
            val matchesSearch = if (cleanQuery.isBlank()) true
            else relative.name.contains(cleanQuery, ignoreCase = true) ||
                relative.phone.contains(cleanQuery)

            val matchesCategory = degreeFilter == null || relative.relationshipDegree == degreeFilter
            matchesSearch && matchesCategory
        }.sortedWith(
            compareBy<Relative> { relative ->
                if (relative.lastContactDate == 0L) 0L
                else relative.lastContactDate + (relative.contactIntervalDays * 86_400_000L)
            }.thenBy { relative ->
                relative.relationshipDegree.priority
            }.thenBy { it.name }
        )
    }
}
