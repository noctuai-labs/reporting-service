package com.noctuai.reportingservice.repository

import com.noctuai.reportingservice.entity.AlarmingEventEntity
import com.noctuai.reportingservice.model.alarmingevent.streaming.AlarmingEventIgnoredInclusion
import com.noctuai.reportingservice.model.alarmingevent.streaming.AlarmingEventResolvedInclusion
import com.noctuai.reportingservice.model.common.AnalyticsType
import jakarta.persistence.EntityManager
import jakarta.persistence.criteria.CriteriaBuilder
import jakarta.persistence.criteria.CriteriaQuery
import jakarta.persistence.criteria.Expression
import jakarta.persistence.criteria.Path
import org.springframework.stereotype.Component
import java.time.OffsetDateTime
import kotlin.reflect.KProperty1

data class AlarmingEventDBFilter(
    val streamIds: Set<String>?,
    val analyticsTypes: Set<AnalyticsType>?,
    val favouriteOnly: Boolean,
    val ignoredInclusion: AlarmingEventIgnoredInclusion,
    val resolvedInclusion: AlarmingEventResolvedInclusion,
    val timeFrameFrom: OffsetDateTime,
    val timeFrameTo: OffsetDateTime
)

interface FilterableAlarmingEventRepository {
    fun findByFilterSortedByTimestamp(filter: AlarmingEventDBFilter): List<AlarmingEventEntity>
}

@Component
class FilterableAlarmingEventRepositoryImpl(
    private val entityManager: EntityManager
) : FilterableAlarmingEventRepository {
    override fun findByFilterSortedByTimestamp(filter: AlarmingEventDBFilter): List<AlarmingEventEntity> {
        val context = AlarmingEventCriteriaContext(entityManager.criteriaBuilder)
        val filterQuery = context.createFilterQuery(filter)
        return entityManager.createQuery(filterQuery).resultList
    }
}

private class AlarmingEventCriteriaContext(
    private val criteriaBuilder: CriteriaBuilder,
) {
    private val criteriaQuery = criteriaBuilder.createQuery(AlarmingEventEntity::class.java)
    private val root = criteriaQuery.from(AlarmingEventEntity::class.java)

    fun createFilterQuery(filter: AlarmingEventDBFilter): CriteriaQuery<AlarmingEventEntity> {
        val predicates = listOfNotNull(
            filter.streamIds?.let { ids -> withStreamIdsIn(ids) },
            filter.analyticsTypes?.let { analyticsTypes -> withAnalyticsTypeIn(analyticsTypes) },
            withinTimeFrame(filter.timeFrameFrom, filter.timeFrameTo),
            if (filter.favouriteOnly) favourite() else null,
            withIgnoredInclusionOrNull(filter.ignoredInclusion),
            withResolvedInclusionOrNull(filter.resolvedInclusion)
        )
        return criteriaQuery
            .where(*predicates.toTypedArray())
            .orderBy(criteriaBuilder.asc(root[AlarmingEventEntity::telemetryTimestamp]))
    }

    private fun withStreamIdsIn(ids: Set<String>) =
        criteriaBuilder.within(root[AlarmingEventEntity::streamId], ids)

    private fun withAnalyticsTypeIn(analyticsTypes: Set<AnalyticsType>) =
        criteriaBuilder.within(root[AlarmingEventEntity::analyticsType], analyticsTypes)

    private fun withinTimeFrame(from: OffsetDateTime, to: OffsetDateTime) =
        criteriaBuilder.between(root[AlarmingEventEntity::telemetryTimestamp], from, to)

    private fun favourite() = criteriaBuilder.isTrue(root[AlarmingEventEntity::isFavourite])

    private fun withIgnoredInclusionOrNull(ignoredInclusion: AlarmingEventIgnoredInclusion) = when (ignoredInclusion) {
        AlarmingEventIgnoredInclusion.IGNORED -> criteriaBuilder.isTrue(root[AlarmingEventEntity::isIgnored])
        AlarmingEventIgnoredInclusion.UNIGNORED -> criteriaBuilder.isFalse(root[AlarmingEventEntity::isIgnored])
        AlarmingEventIgnoredInclusion.ALL -> null
    }

    private fun withResolvedInclusionOrNull(resolvedInclusion: AlarmingEventResolvedInclusion) =
        when (resolvedInclusion) {
            AlarmingEventResolvedInclusion.RESOLVED -> criteriaBuilder.isTrue(root[AlarmingEventEntity::isResolved])
            AlarmingEventResolvedInclusion.UNRESOLVED -> criteriaBuilder.isFalse(root[AlarmingEventEntity::isResolved])
            AlarmingEventResolvedInclusion.ALL -> null
        }
}

private operator fun <E : Any, T : Any> Path<E>.get(property: KProperty1<E, T>): Path<T> = get(property.name)

private fun <T> CriteriaBuilder.within(expression: Expression<T>, values: Iterable<T>) =
    `in`(expression).apply { values.forEach(::value) }
