package com.github.catizard.ginger.event.service

import com.github.catizard.ginger.admin.OperatorContext
import com.github.catizard.ginger.event.mapper.EventLogMapper
import com.github.catizard.ginger.event.model.*
import com.github.catizard.ginger.util.AppTime
import com.github.catizard.ginger.util.PageResponse
import org.springframework.stereotype.Component
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import org.springframework.transaction.event.TransactionPhase
import org.springframework.transaction.event.TransactionalEventListener
import tools.jackson.databind.ObjectMapper
import java.time.Instant
import java.time.LocalDate
import java.time.temporal.ChronoField
import java.time.temporal.ChronoUnit

@Service
class EventLogService(
    val objectMapper: ObjectMapper,
    val mapper: EventLogMapper
) {
    fun<T> insert(insertEventLogVo: InsertEventLogVo<T>) {
        val entity = insertEventLogVo.toEntity(objectMapper)
        mapper.insert(entity)
    }

    fun manualNote(insertVo: InsertManualEventLogVo) {
        val entity = ManualEventLogVo(insertVo.message, OperatorContext.safeGet()).toEntity()
        mapper.insert(entity)
    }

    fun selectList(queryVo: QueryEventLogVo): List<EventLog> {
        return mapper.selectList(queryVo)
    }

    fun pageList(queryVo: QueryEventLogVo): PageResponse<List<EventLog>> {
        val count = mapper.selectCount(queryVo)
        val eventLogs = mapper.selectList(queryVo)
        return PageResponse(queryVo, count, eventLogs)
    }

    fun deleteAll() {
        mapper.deleteAll()
    }

    @Transactional
    fun selectDaySections(queryVo: QueryEventLogDaySectionVo): EventLogDaySectionSummaryDto {
        val endAt = queryVo.beforeDate ?: LocalDate.now(AppTime.ZONE).plusDays(1)
        val rawDays = mapper.selectBatchDays(endAt, queryVo.limitDays + 1)
        val days = rawDays.take(queryVo.limitDays)
        if (days.isEmpty()) {
            return EventLogDaySectionSummaryDto()
        }

        val aggregatedEventGroup = mapper.selectAggregatableEventsGroup(days, EventType.UnaggregatableEventNames)
        val unaggregatedEventGroup = mapper.selectUnaggregatableEvent(days, EventType.UnaggregatableEventNames)

        val daysToEventGroups = mutableMapOf<LocalDate, MutableList<AggregatedEventGroup>>()
        fun weaveEvents(eventGroup: List<AggregatedEventGroup>) {
            eventGroup.forEach {
                daysToEventGroups.putIfAbsent(it.date, mutableListOf())
                daysToEventGroups[it.date]!!.add(it)
            }
        }

        weaveEvents(aggregatedEventGroup)
        weaveEvents(unaggregatedEventGroup)

        val daySections = daysToEventGroups.map { (date, eventGroups) ->
            EventLogDaySection(
                date = date,
                groups = eventGroups
            )
        }.sortedByDescending { it.date }

        val hasMore = rawDays.size > queryVo.limitDays
        return EventLogDaySectionSummaryDto(
            days = daySections,
            nextCursor = if (hasMore) days.last() else null,
            hasMore = hasMore
        )
    }
}

@Component
class EventLogListener(
    val service: EventLogService,
) {
    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    fun onPackageUpload(event: PackageUploadEvent) {
        service.insert(InsertEventLogVo(
            eventType = EventType.UPLOAD_PACKAGE,
            payload = event,
            createUser = event.actor,
        ))
    }

    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    fun onPackageDelete(event: PackageDeleteEvent) {
        service.insert(InsertEventLogVo(
            eventType = EventType.DELETE_PACKAGE,
            payload = event,
            createUser = event.actor,
        ))
    }

    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    fun onTableCreate(event: TableCreateEvent) {
        service.insert(InsertEventLogVo(
            eventType = EventType.CREATE_TABLE,
            payload = event,
            createUser = event.actor,
        ))
    }

    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    fun onTableDelete(event: TableDeleteEvent) {
        service.insert(InsertEventLogVo(
            eventType = EventType.DELETE_TABLE,
            payload = event,
            createUser = event.actor,
        ))
    }
}
