package com.github.catizard.ginger.event.model

import com.fasterxml.jackson.annotation.JsonIgnore
import com.fasterxml.jackson.annotation.JsonProperty
import com.github.catizard.ginger.util.HasPage
import com.github.catizard.ginger.util.PageRequest
import tools.jackson.databind.ObjectMapper
import java.time.Instant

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

enum class EventType {
    // When admin uploads a package
    UPLOAD_PACKAGE,
    // When admin deletes a package
    DELETE_PACKAGE,
    // A manual note created by admin
    MANUAL_NOTE,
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