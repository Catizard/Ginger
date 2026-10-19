package com.github.catizard.ginger.event.service

import com.github.catizard.ginger.admin.OperatorContext
import com.github.catizard.ginger.event.model.EventType
import com.github.catizard.ginger.event.model.PackageDeleteEvent
import com.github.catizard.ginger.event.model.PackageUploadEvent
import com.github.catizard.ginger.event.model.QueryEventLogVo
import org.junit.jupiter.api.AfterEach
import org.junit.jupiter.api.Nested
import org.junit.jupiter.api.Test
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.test.context.SpringBootTest
import org.springframework.context.ApplicationEventPublisher
import org.springframework.transaction.support.TransactionTemplate
import tools.jackson.databind.ObjectMapper
import tools.jackson.module.kotlin.readValue
import kotlin.test.assertEquals
import kotlin.test.assertNotEquals

@SpringBootTest
class EventLogListenerTest {
    @Autowired
    private lateinit var eventLogService: EventLogService

    @Autowired
    private lateinit var eventPublisher: ApplicationEventPublisher

    @Autowired
    private lateinit var objectMapper: ObjectMapper

    @Autowired
    private lateinit var transactionTemplate: TransactionTemplate

    @Nested
    inner class PublishEventTest {

        @AfterEach
        fun cleanup() {
            eventLogService.deleteAll()
        }

        @Test
        fun `publish a package upload event`() {
            OperatorContext.set("Catizard")
            transactionTemplate.execute {
                eventPublisher.publishEvent(PackageUploadEvent(
                    actor = OperatorContext.safeGet(),
                    fileName = "TEST.7z"
                ))
            }

            val events = eventLogService.selectList(QueryEventLogVo())
            assertEquals(1, events.size)

            val event = events[0]
            assertEquals("Catizard", event.createUser)
            assertEquals(EventType.UPLOAD_PACKAGE.name, event.eventType)
            assertNotEquals(0, event.id)

            val payload = objectMapper.readValue<PackageUploadEvent>(event.payload)
            assertEquals("Catizard", payload.actor)
            assertEquals("TEST.7z", payload.fileName)
        }

        @Test
        fun `publish a package delete event`() {
            OperatorContext.set("Catizard")
            transactionTemplate.execute {
                eventPublisher.publishEvent(PackageDeleteEvent(
                    actor = OperatorContext.safeGet(),
                    fileNames = listOf("Test.7z")
                ))
            }

            val events = eventLogService.selectList(QueryEventLogVo())
            assertEquals(1, events.size)

            val event = events[0]
            assertEquals("Catizard", event.createUser)
            assertEquals(EventType.DELETE_PACKAGE.name, event.eventType)
            assertNotEquals(0, event.id)

            val payload = objectMapper.readValue<PackageDeleteEvent>(event.payload)
            assertEquals("Catizard", payload.actor)
            assertEquals("TEST.7z", payload.fileNames[0])
        }

        @Test
        fun `publish an event without explicit actor`() {
            OperatorContext.clear()
            transactionTemplate.execute {
                eventPublisher.publishEvent(PackageUploadEvent(
                    actor = OperatorContext.safeGet(),
                    fileName = "TEST.7z"
                ))
            }

            val events = eventLogService.selectList(QueryEventLogVo())
            assertEquals(1, events.size)

            val event = events[0]
            assertEquals(OperatorContext.DEFAULT_SYSTEM_OPERATOR, event.createUser)
            assertEquals(EventType.UPLOAD_PACKAGE.name, event.eventType)
            assertNotEquals(0, event.id)

            val payload = objectMapper.readValue<PackageUploadEvent>(event.payload)
            assertEquals(OperatorContext.DEFAULT_SYSTEM_OPERATOR, payload.actor)
            assertEquals("TEST.7z", payload.fileName)
        }
    }
}