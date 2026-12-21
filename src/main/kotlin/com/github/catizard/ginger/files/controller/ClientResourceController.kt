package com.github.catizard.ginger.files.controller

import com.github.catizard.ginger.files.model.ClientResource
import com.github.catizard.ginger.files.model.QueryClientResourceVo
import com.github.catizard.ginger.files.service.ClientResourceService
import com.github.catizard.ginger.util.MustBePaged
import com.github.catizard.ginger.util.PageResponse
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController

@RestController
@RequestMapping("/api/v1/clients")
class ClientResourceController(
    private val service: ClientResourceService
) {
    @MustBePaged
    @PostMapping("/selectList")
    fun selectList(@RequestBody queryVo: QueryClientResourceVo): ResponseEntity<PageResponse<List<ClientResource>>> {
        return ResponseEntity.ok(service.selectList(queryVo))
    }
}