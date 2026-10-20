package com.github.catizard.ginger.event.model

import com.fasterxml.jackson.annotation.JsonFormat
import com.fasterxml.jackson.annotation.JsonIgnore
import com.fasterxml.jackson.annotation.JsonProperty
import com.github.catizard.ginger.util.HasPage
import com.github.catizard.ginger.util.PageRequest
import tools.jackson.databind.ObjectMapper
import java.time.Instant
import java.time.LocalDate

data class EventLog(
    val id: Int = 0,
    val eventType: String = "",
    val payload: String = "",
    val createTime: Instant = Instant.now(),
    val createUser: String = "",
) {
    // Make mybatis happy
    constructor(): this(
        id = -1,
        eventType = "",
        payload = "",
        createTime = Instant.now(),
        createUser = ""
    )
}

class InsertEventLogVo<T>(
    val eventType: EventType,
    val payload: T,
    val createUser: String,
) {
    fun toEntity(objectMapper: ObjectMapper): EventLog {
        return EventLog(
            id = 0,
            eventType = eventType.name,
            payload = objectMapper.writeValueAsString(payload),
            createUser = createUser
        )
    }
}

class ManualEventLogVo(
    val message: String,
    val createUser: String,
) {
    fun toEntity(): EventLog {
        return EventLog(
            id = 0,
            eventType = EventType.MANUAL_NOTE.name,
            payload = message,
            createUser = createUser,
        )
    }
}

class InsertManualEventLogVo(
    val message: String,
)

enum class EventType(
    val aggregatable: Boolean
) {
    // When admin uploads a package
    UPLOAD_PACKAGE(true),
    // When admin deletes a package
    DELETE_PACKAGE(true),
    // When admin creates a table
    CREATE_TABLE(false),
    // When admin deletes a table
    DELETE_TABLE(false),
    // A manual note created by admin
    MANUAL_NOTE(false);

    companion object {
        val UnaggregatableEvents: List<EventType> =
            EventType.entries.filter { !it.aggregatable }.toList()

        val UnaggregatableEventNames: List<String> =
            UnaggregatableEvents.map { it.name }
    }
}

class QueryEventLogVo(
    @JsonProperty("pageRequest")
    val page: PageRequest? = null,
    val eventType: String? = null,
    val createUser: String? = null,
    val createTimeStart: Instant? = null,
    val createTimeEnd: Instant? = null,
): HasPage {
    @JsonIgnore
    override fun getPageRequest(): PageRequest? {
        return page
    }
}

class QueryEventLogDaySectionVo(
    // Set the query range as [0, beforeDate), when null, beforeDate will be converted into
    //  tomorrow in day unit(or equals to query the range [0, today]
    @JsonFormat(pattern = "yyyy-MM-dd")
    val beforeDate: LocalDate? = null,
    // The maximum day count to step forwards; defaults to 1
    val limitDays: Int = 1,
)

class EventLogDaySectionSummaryDto(
    val days: List<EventLogDaySection>,
    @JsonFormat(pattern = "yyyy-MM-dd")
    val nextCursor: LocalDate? = null,
    val hasMore: Boolean
) {
    /**
     * Create an empty summary result
     */
    constructor(): this(emptyList(), null, hasMore = false)
}

class EventLogDaySection(
    @JsonFormat(pattern = "yyyy-MM-dd")
    val date: LocalDate,
    val groups: List<AggregatedEventGroup>
)

/**
 * AggregatedEventGroup represents a group of events, created in one day and from one user
 *  Normally, the events here are aggregatable. For example, we can easily use this class
 *  to describe a 'package upload' event.
 *  However, in order to make the result sends to the frontend less complicated. The
 *  unaggregatable events are also returned as an instance of AggregataedEventGroup.
 *  This time, the group only contains one event and it'll be sent too. We can use
 *  [aggregatable] to distinguish these two types.
 */
class AggregatedEventGroup(
    @JsonFormat(pattern = "yyyy-MM-dd")
    val date: LocalDate,
    val createUser: String,
    val eventType: String,
    val count: Int,
    val aggregatable: Boolean,
    /**
     * Only having meaning when [aggregatable] is false
     */
    val payload: String,
)