package com.github.catizard.ginger.event.controller

import com.github.catizard.ginger.event.model.EventLogDaySectionSummaryDto
import com.github.catizard.ginger.event.model.QueryEventLogDaySectionVo
import com.github.catizard.ginger.event.service.EventLogService
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController

@RestController
@RequestMapping("/api/v1/event")
class EventLogController(
    private val eventLogService: EventLogService
) {

    /**
     * Query grouped events before a specified date, sperating in day unit
     *
     * @return A list of summaries, each summary represents one day's events
     */
    @PostMapping("/selectDaySections")
    fun selectDaySections(@RequestBody queryVo: QueryEventLogDaySectionVo): ResponseEntity<EventLogDaySectionSummaryDto> {
        return ResponseEntity.ok(eventLogService.selectDaySections(queryVo))
    }

}