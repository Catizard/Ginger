package com.github.catizard.ginger.admin.controller

import com.github.catizard.ginger.files.model.FileEntryDto
import com.github.catizard.ginger.files.model.BanPackageVo
import com.github.catizard.ginger.files.model.RegisterPackageVo
import com.github.catizard.ginger.files.service.FileMismatchService
import com.github.catizard.ginger.files.service.FilesService
import com.github.catizard.ginger.reconcile.ReconcileRunService
import com.github.catizard.ginger.reconcile.ReconcileRunType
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
    private val service: FilesService,
    private val fileMismatchService: FileMismatchService,
    private val reconcileRunService: ReconcileRunService
) {
    /**
     * Register a package. This endpoint doesn't upload the file onto the actual storage service: it only stores the
     *  index data of the package.
     */
    @PostMapping("/register/package")
    fun registerPackage(@RequestBody queryVo: RegisterPackageVo): ResponseEntity<Unit> {
        if (queryVo.models.isEmpty() || queryVo.fileManifest.isEmpty()) return ResponseEntity.internalServerError().build()
        if (queryVo.models.any { it.md5.isEmpty() || it.sha256.isEmpty() }) return ResponseEntity.internalServerError().build()
        service.registerPackage(queryVo)
        return ResponseEntity.ok().build()
    }

    /**
     * Delete registered package by sabun's md5 hash list. This package can delete 0 or multiple packages, this behavior
     *  is designed to potienly remove the duplicate packages.
     *
     * This endpoint doesn't delete the file that's actually stored in the storage service
     * TODO: Change parameter from md5 list to id list
     *
     * @param md5s md5 list of the sabuns that wants to be deleted
     */
    @PostMapping("/delete")
    fun delete(@RequestBody md5s: List<String>): ResponseEntity<Unit> {
        service.delete(md5s)
        return ResponseEntity.ok().build()
    }

    /**
     * Delete a registered package.
     *
     * This endpoint doesn't delete the file that's actually stored in the storage service, for such ability, see
     *  [fullDelete] instead
     */
    @GetMapping("/delete/{id}")
    fun delete(@PathVariable id: Int): ResponseEntity<Unit> {
        service.delete(id)
        return ResponseEntity.ok().build()
    }

    /**
     * Delete a registered package and its storage in the storage service. This endpoint doesn't ensure the delete is
     *  success or nothing. It's possible that the actual storage has been deleted but the server still stores the index
     *  to this package.
     */
    @GetMapping("/fullDelete/{id}")
    fun fullDelete(@PathVariable id: Int): ResponseEntity<Unit> {
        service.fullDelete(id)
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

    /**
     * Ban a package if it hasn't been banned
     */
    @PostMapping("/ban")
    fun banPackage(@RequestBody param: BanPackageVo): ResponseEntity<Unit> {
        service.banPackage(param)
        return ResponseEntity.ok().build()
    }

    /**
     * Unban a package if it has been banned
     */
    @GetMapping("/unban/{id}")
    fun unbanPackage(@PathVariable("id") id: Int): ResponseEntity<Unit> {
        service.unbanPackage(id)
        return ResponseEntity.ok().build()
    }

    @GetMapping("/audit")
    fun audit(): ResponseEntity<Unit> {
        val reconcileRun = reconcileRunService.start(ReconcileRunType.AUDIT_MISMATCH_FILES)
        try {
            fileMismatchService.auditFiles()
        } catch (ex: Exception) {
            reconcileRunService.endWithException(reconcileRun, ex)
            throw ex
        }
        reconcileRunService.endProperly(reconcileRun)
        return ResponseEntity.ok().build()
    }
}