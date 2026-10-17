package com.github.catizard.ginger.admin.controller

import com.github.catizard.ginger.event.model.EventLog
import com.github.catizard.ginger.event.model.InsertManualEventLogVo
import com.github.catizard.ginger.event.model.QueryEventLogVo
import com.github.catizard.ginger.event.service.EventLogService
import com.github.catizard.ginger.util.MustBePaged
import com.github.catizard.ginger.util.PageResponse
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController

@RestController
@RequestMapping("/api/v1/admin/event")
class AdminEventLogController(
    val service: EventLogService,
) {

    /**
     * Register a manual note from an admin
     */
    @PostMapping("/manual")
    fun manual(@RequestBody insertVo: InsertManualEventLogVo): ResponseEntity<Unit> {
        return ResponseEntity.ok(service.manualNote(insertVo))
    }

    @MustBePaged
    @PostMapping("/selectList")
    fun selectList(@RequestBody queryVo: QueryEventLogVo): ResponseEntity<PageResponse<List<EventLog>>> {
        return ResponseEntity.ok(service.pageList(queryVo))
    }
}