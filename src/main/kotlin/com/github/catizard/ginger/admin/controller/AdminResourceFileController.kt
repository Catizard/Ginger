package com.github.catizard.ginger.admin.controller

import com.github.catizard.ginger.resource.model.QueryResourcePendingVo
import com.github.catizard.ginger.resource.model.RegisterResourceConfirmVo
import com.github.catizard.ginger.resource.model.RegisterResourceDto
import com.github.catizard.ginger.resource.model.RegisterResourceVo
import com.github.catizard.ginger.resource.model.ResourcePending
import com.github.catizard.ginger.resource.service.ResourcePendingService
import com.github.catizard.ginger.util.MustBePaged
import com.github.catizard.ginger.util.PageResponse
import jakarta.validation.Valid
import org.springframework.http.ResponseEntity
import org.springframework.validation.annotation.Validated
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController

@Validated
@RestController
@RequestMapping("/api/v1/admin/resources")
class AdminResourceFileController(
    private val resourcePendingService: ResourcePendingService,
) {
    /**
     * Start the process of uploading a resource file. This endpoint's behavior is similar
     *  to [AdminFilesController.registerInitialize], and so are the rest endpoints.
     * The major difference here is resource files don't have a symbol that could be used
     *  as a evidence to determine whether this is a newer version of an old one or not
     *  Therefore, the client side is forced to carry the old entry's id to distinguish
     *  this case.
     */
    @PostMapping("/register/initialize")
    fun initialize(
        @RequestBody @Valid registerResourceVo: RegisterResourceVo
    ): ResponseEntity<RegisterResourceDto> {
        return ResponseEntity.ok(resourcePendingService.initialize(registerResourceVo))
    }

    @PostMapping("/register/confirm")
    fun confirm(
        @RequestBody @Valid registerConfirmVo: RegisterResourceConfirmVo
    ): ResponseEntity<Unit> {
        resourcePendingService.confirm(registerConfirmVo)
        return ResponseEntity.ok().build()
    }

    @GetMapping("/register/cancel/{id}")
    fun cancel(@PathVariable("id") id: Int): ResponseEntity<Unit> {
        resourcePendingService.cancel(id)
        return ResponseEntity.ok().build()
    }

    @MustBePaged
    @PostMapping("/selectPendingResourcesList")
    fun selectPendingResourcesList(
        @RequestBody queryVo: QueryResourcePendingVo
    ): ResponseEntity<PageResponse<List<ResourcePending>>> {
        return ResponseEntity.ok(resourcePendingService.pageList(queryVo))
    }

    @GetMapping("/deleteAllAwaitPendings")
    fun deleteAllAwaitPendings(): ResponseEntity<Unit> {
        resourcePendingService.deleteAllAwaitPendings()
        return ResponseEntity.ok().build()
    }
}
