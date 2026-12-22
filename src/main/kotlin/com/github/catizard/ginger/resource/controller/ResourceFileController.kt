package com.github.catizard.ginger.resource.controller

import com.github.catizard.ginger.resource.model.ResourceFile
import com.github.catizard.ginger.resource.model.QueryResourceFileVo
import com.github.catizard.ginger.resource.service.ResourceFileService
import com.github.catizard.ginger.util.MustBePaged
import com.github.catizard.ginger.util.PageResponse
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController

/**
 * Resource file module provides extra contents for the bms environment. E.g. clients.
 */
@RestController
@RequestMapping("/api/v1/resource")
class ResourceFileController(
    private val service: ResourceFileService
) {
    @MustBePaged
    @PostMapping("/selectList")
    fun selectList(@RequestBody queryVo: QueryResourceFileVo): ResponseEntity<PageResponse<List<ResourceFile>>> {
        return ResponseEntity.ok(service.selectList(queryVo))
    }
}