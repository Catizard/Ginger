package com.github.catizard.ginger.admin.controller

import com.github.catizard.ginger.resource.model.UploadFileInfoVo
import com.github.catizard.ginger.resource.service.ResourceFileService
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController

@RestController
@RequestMapping("/api/v1/admin/resources")
class AdminResourceFileController(
    private val service: ResourceFileService,
) {
    /**
     * Start the process of uploading a client resource. This endpoint's behavior is similar
     *  to [AdminFilesController.registerInitialize], and so are the rest endpoints.
     */
    @PostMapping("/register/initialize")
    fun initialize(@RequestBody uploadFileInfoVo: UploadFileInfoVo): ResponseEntity<Unit> {
        TODO()
    }

    @PostMapping("/register/confirm")
    fun registerConfirm(@RequestBody registerConfirmVo: Any): ResponseEntity<Unit> {
        TODO()
    }

    @GetMapping("/register/cancel/{id}")
    fun registerCancel(@PathVariable("id") id: Int): ResponseEntity<Unit> {
        TODO()
    }
}