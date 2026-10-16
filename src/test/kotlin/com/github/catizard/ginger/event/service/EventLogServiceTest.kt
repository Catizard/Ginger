package com.github.catizard.ginger.event.service

import com.github.catizard.ginger.BaseMariaDBTest
import com.github.catizard.ginger.admin.OperatorContext
import com.github.catizard.ginger.event.model.EventType
import com.github.catizard.ginger.event.model.PackageDeleteEvent
import com.github.catizard.ginger.event.model.PackageUploadEvent
import com.github.catizard.ginger.event.model.QueryEventLogVo
import org.junit.jupiter.api.Nested
import org.junit.jupiter.api.Test
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.test.context.SpringBootTest
import org.springframework.context.ApplicationEventPublisher
import org.springframework.transaction.annotation.Transactional
import tools.jackson.databind.ObjectMapper
import kotlin.test.assertEquals
import kotlin.test.assertNotEquals
import tools.jackson.module.kotlin.readValue

@Transactional
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.NONE)
class EventLogServiceTest: BaseMariaDBTest() {
    @Autowired
    private lateinit var eventLogService: EventLogService

    @Nested
    @Transactional
    inner class SmokeTest {
        @Test
        fun `manual note published by admin`() {
            OperatorContext.set("Catizard")
            eventLogService.manualNote("Hello World")

            val events = eventLogService.selectList(QueryEventLogVo())
            assertEquals(1, events.size)

            val event = events[0]
            assertEquals("Catizard", event.createUser)
            assertEquals("Hello World", event.payload)
            assertEquals(EventType.MANUAL_NOTE.name, event.eventType)
            assertNotEquals(0, event.id)
        }
    }
}