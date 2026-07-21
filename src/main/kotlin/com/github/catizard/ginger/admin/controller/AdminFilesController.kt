package com.github.catizard.ginger.admin.controller

import com.github.catizard.ginger.files.model.FileEntryDto
import com.github.catizard.ginger.files.HealthReportDto
import com.github.catizard.ginger.files.model.RegisterPackageVo
import com.github.catizard.ginger.files.service.FilesService
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController

@RestController
@RequestMapping("/api/v1/admin/files")
class AdminFilesController(
    private val service: FilesService
) {
    /**
     * Register a package. This endpoint doesn't upload the file onto the actual storage service: it only stores the
     *  index data of the package.
     *
     * TODO: Before uploading this, the internal toybox project must be updated with corresponding behavior change
     */
    @PostMapping("/register/package")
    fun registerPackage(@RequestBody queryVo: RegisterPackageVo): ResponseEntity<Unit> {
        if (queryVo.models.isEmpty()) return ResponseEntity.internalServerError().build()
        if (queryVo.models.any { it.md5.isEmpty() || it.sha256.isEmpty() }) return ResponseEntity.internalServerError().build()
        service.registerPackage(queryVo)
        return ResponseEntity.ok().build()
    }

    /**
     * Generates a health report. Currently only for internal check usage.
     */
    @GetMapping("/health")
    fun health(): ResponseEntity<HealthReportDto> {
        return ResponseEntity.ok(service.health())
    }

    /**
     * Delete a registered package. This endpoint doesn't delete the file that's actually stored on the storage service
     *
     * TODO: Change parameter from md5 list to id list
     *
     * @param md5s md5 list of the sabuns that wants to be deleted
     */
    @PostMapping("/delete")
    fun delete(@RequestBody md5s: List<String>): ResponseEntity<Unit> {
        service.delete(md5s)
        return ResponseEntity.ok().build()
    }

    @GetMapping("/delete/{id}")
    fun delete(@PathVariable id: Int): ResponseEntity<Unit> {
        service.delete(id)
        return ResponseEntity.ok().build()
    }

    /**
     * Query meta data of packages. Currently only for internal usage.
     *
     * @apiNote this endpoint can be very slow, the calling side must considers chunk its queries into batches.
     *  Otherwise, it's very easy to trigger the time wall of cloudflare that aborts the connection early
     * @param md5s md5 list of the querying sabuns
     */
    @PostMapping("/package/batch")
    fun queryPackageBatch(@RequestBody md5s: List<String>): ResponseEntity<List<FileEntryDto>> {
        if (md5s.isEmpty()) return ResponseEntity.ok(listOf())
        val pkgs = service.queryPackage(md5s) ?: listOf()
        return ResponseEntity.ok(pkgs)
    }
}