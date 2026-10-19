package com.github.catizard.ginger.event.service

import com.github.catizard.ginger.BaseMariaDBTest
import com.github.catizard.ginger.admin.OperatorContext
import com.github.catizard.ginger.event.mapper.EventLogMapper
import com.github.catizard.ginger.event.model.*
import com.github.catizard.ginger.util.AppTime
import org.junit.jupiter.api.Nested
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertNotNull
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.test.context.SpringBootTest
import org.springframework.transaction.annotation.Transactional
import java.time.Instant
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotEquals
import kotlin.test.assertNull
import kotlin.test.assertTrue

@Transactional
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.NONE)
class EventLogServiceTest: BaseMariaDBTest() {
    @Autowired
    private lateinit var eventLogService: EventLogService

    @Autowired
    private lateinit var eventLogMapper: EventLogMapper

    @Nested
    @Transactional
    inner class SmokeTest {
        @Test
        fun `manual note published by admin`() {
            OperatorContext.set("Catizard")
            eventLogService.manualNote(InsertManualEventLogVo("Hello World"))

            val events = eventLogService.selectList(QueryEventLogVo())
            assertEquals(1, events.size)

            val event = events[0]
            assertEquals("Catizard", event.createUser)
            assertEquals("Hello World", event.payload)
            assertEquals(EventType.MANUAL_NOTE.name, event.eventType)
            assertNotEquals(0, event.id)
        }
    }

    @Nested
    @Transactional
    inner class QueryDaySectionsTest {
        private val d18 = LocalDate.of(2026, 10, 18)
        private val d17 = LocalDate.of(2026, 10, 17)
        private val d16 = LocalDate.of(2026, 10, 16)

        private fun insert(
            date: LocalDate,
            time: LocalTime = LocalTime.of(10, 0),
            user: String = "alice",
            type: String = "package.upload",
            payload: String = "{}",
        ) {
            eventLogMapper.insert(EventLog(
                eventType = type,
                payload = payload,
                createTime = LocalDateTime.of(date, time).atZone(AppTime.ZONE).toInstant(),
                createUser = user,
            ))
        }

        private fun query(beforeDate: LocalDate? = null, limitDays: Int = 7) =
            QueryEventLogDaySectionVo(beforeDate = beforeDate, limitDays = limitDays)

        private fun EventLogDaySectionSummaryDto.dateList(): List<LocalDate> = days.map { it.date }

        @Test
        fun `empty database returns empty DTO`() {
            val result = eventLogService.selectDaySections(query(limitDays = 7))

            assertTrue(result.days.isEmpty(), "days should be empty")
            assertNull(result.nextCursor, "nextCursor should be null")
            assertFalse(result.hasMore, "hasMore should be false")
        }

        @Test
        fun `single page with fewer days than limit returns hasMore=false and null cursor`() {
            insert(d18)
            insert(d17)

            val result = eventLogService.selectDaySections(query(limitDays = 7))

            assertFalse(result.hasMore)
            assertNull(result.nextCursor)
            assertEquals(listOf(d18, d17), result.dateList())
        }

        @Test
        fun `page with more days than limit returns hasMore=true and cursor at last kept day`() {
            insert(d18)
            insert(d17)
            insert(d16)

            val result = eventLogService.selectDaySections(query(limitDays = 2))

            assertTrue(result.hasMore)
            assertNotNull(result.nextCursor)
            assertEquals(d17, result.nextCursor)
            assertEquals(listOf(d18, d17), result.dateList())
            assertFalse(result.dateList().contains(d16), "10-16 should not be on page 1")
        }

        @Test
        fun `same day same user same type is aggregated into one group with correct count`() {
            insert(d18, LocalTime.of(9, 0))
            insert(d18, LocalTime.of(10, 0))
            insert(d18, LocalTime.of(11, 0))
            insert(d18, LocalTime.of(14, 0))
            insert(d18, LocalTime.of(18, 0))
            insert(d18, LocalTime.of(12, 0), user = "bob")
            insert(d18, LocalTime.of(13, 0), user = "bob")

            val result = eventLogService.selectDaySections(query(limitDays = 7))

            assertEquals(1, result.days.size)
            val groups = result.days.single().groups
            assertEquals(2, groups.size)
            assertEquals(5, groups.single { it.createUser == "alice" }.count)
            assertEquals(2, groups.single { it.createUser == "bob" }.count)
            assertTrue(groups.all { it.aggregatable }, "all groups should be aggregatable")
        }

        @Test
        fun `unaggregatable event type is returned as one group per event`() {
            insert(d18, LocalTime.of(9, 0), type = "MANUAL_NOTE", payload = "{\"n\":1}")
            insert(d18, LocalTime.of(10, 0), type = "MANUAL_NOTE", payload = "{\"n\":2}")
            insert(d18, LocalTime.of(11, 0), type = "MANUAL_NOTE", payload = "{\"n\":3}")

            val result = eventLogService.selectDaySections(query(limitDays = 7))

            assertEquals(1, result.days.size)
            val groups = result.days.single().groups
            assertEquals(3, groups.size)
            assertTrue(groups.all { !it.aggregatable }, "all groups should be unaggregatable")
            assertTrue(groups.all { it.count == 1 }, "each group should have count=1")
            assertEquals(
                setOf("{\"n\":1}", "{\"n\":2}", "{\"n\":3}"),
                groups.map { it.payload }.toSet(),
            )
        }

        @Test
        fun `aggregated and unaggregated events of the same day are merged in one day section`() {
            insert(d18, LocalTime.of(9, 0), type = "package.upload")
            insert(d18, LocalTime.of(10, 0), type = "package.upload")
            insert(d18, LocalTime.of(11, 0), type = "MANUAL_NOTE", payload = "{\"n\":1}")

            val result = eventLogService.selectDaySections(query(limitDays = 7))

            assertEquals(1, result.days.size)
            val groups = result.days.single().groups
            assertEquals(2, groups.size)
            assertEquals(2, groups.single { it.eventType == "package.upload" }.count)
            assertEquals(1, groups.single { it.eventType == "MANUAL_NOTE" }.count)
        }

        @Test
        fun `days are sorted descending even when a day has only unaggregatable events`() {
            insert(d18, type = "package.upload")
            insert(d17, type = "MANUAL_NOTE", payload = "{}")
            insert(d16, type = "package.upload")

            val result = eventLogService.selectDaySections(query(limitDays = 7))

            assertEquals(listOf(d18, d17, d16), result.dateList())
        }

        @Test
        fun `second page starts strictly after cursor day, no duplicate on boundary`() {
            insert(d18, LocalTime.of(9, 0))
            insert(d17, LocalTime.of(9, 0))
            insert(d16, LocalTime.of(9, 0))

            val page1 = eventLogService.selectDaySections(query(limitDays = 2))
            assertEquals(listOf(d18, d17), page1.dateList())
            assertNotNull(page1.nextCursor)

            val page2 = eventLogService.selectDaySections(query(beforeDate = page1.nextCursor, limitDays = 2))
            assertEquals(listOf(d16), page2.dateList())
            assertFalse(page2.hasMore)
        }

        @Test
        fun `events outside the cursor day boundary are excluded`() {
            insert(d17, LocalTime.of(0, 0, 1))
            insert(d17, LocalTime.of(12, 0))
            insert(d17, LocalTime.of(23, 59, 59))
            insert(d18, LocalTime.of(10, 0))

            val page1 = eventLogService.selectDaySections(query(limitDays = 1))
            assertEquals(listOf(d18), page1.dateList())
            assertTrue(page1.hasMore)

            val page2 = eventLogService.selectDaySections(query(beforeDate = page1.nextCursor, limitDays = 1))
            assertEquals(listOf(d17), page2.dateList())
            assertEquals(3, page2.days.single().groups.single().count)
        }

        @Test
        fun `explicit beforeDate excludes days on or after it`() {
            insert(d18)
            insert(d17)
            insert(d16)

            val before = d17
            val result = eventLogService.selectDaySections(query(beforeDate = before, limitDays = 7))

            assertEquals(listOf(d16), result.dateList())
        }

        @Test
        fun `future events beyond now plus one day are excluded`() {
            // 今天的 2 天后是明确的“未来”数据，不应出现在首屏（beforeDate = null）
            val futureDate = LocalDate.now(AppTime.ZONE).plusDays(2)
            insert(futureDate)

            val result = eventLogService.selectDaySections(query(beforeDate = null, limitDays = 7))

            assertFalse(result.dateList().contains(futureDate), "future date should be excluded")
        }
    }
}