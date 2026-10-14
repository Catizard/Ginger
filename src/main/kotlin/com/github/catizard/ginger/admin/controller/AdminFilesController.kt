package com.github.catizard.ginger.admin.controller

import com.github.catizard.ginger.files.model.FileEntryDto
import com.github.catizard.ginger.files.model.BanPackageVo
import com.github.catizard.ginger.files.model.FilePending
import com.github.catizard.ginger.files.model.MinimalFileEntryDto
import com.github.catizard.ginger.files.model.QueryFilePendingVo
import com.github.catizard.ginger.files.model.RegisterCheckDto
import com.github.catizard.ginger.files.model.RegisterCheckVo
import com.github.catizard.ginger.files.model.RegisterConfirmVo
import com.github.catizard.ginger.files.model.RegisterInitializeDto
import com.github.catizard.ginger.files.model.RegisterPackageVo
import com.github.catizard.ginger.files.model.UpdateImageFilesVo
import com.github.catizard.ginger.files.service.FileMismatchService
import com.github.catizard.ginger.files.service.FilePendingService
import com.github.catizard.ginger.files.service.FilesService
import com.github.catizard.ginger.reconcile.ReconcileRunService
import com.github.catizard.ginger.reconcile.ReconcileRunType
import com.github.catizard.ginger.util.MustBePaged
import com.github.catizard.ginger.util.PageResponse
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
    private val reconcileRunService: ReconcileRunService,
    private val filePendingService: FilePendingService
) {

    /**
     * Check multiple packages' status on the server. This function could be slow on querying,
     *  the client, should chunk their queries.
     *
     * @param queryVo An array of the packages that client scanned, as the candidates to be
     *  uploaded, each package should have an id field to let the server returns a
     * @return An array of packages' status, could one of those:
     * - 'FullyComplete': This package is fully covered on the server, no need to upload, the
     *  client is safe to delete
     * - 'FullyMissing': This package is fully missing on the server, the client can upload
     *  this package without any additional works
     * - 'SelfConflict': This package contains same sabuns, which can't be uploaded, the client
     *  must first fix the error before uploading. (It's possible that a package that client
     *  tries to upload, is having same sabuns, but if all the sabuns are covered, it will
     *  have 'FullyComplete' status instead to make client easier to manage)
     * - 'Duplicate': This package collides multiple packages on the server, if the client side
     *  believes the package is fine, then the error must be fixed manually by the managers (Currently unused)
     * - 'Superset': This package is a superset of the package stored on the server
     * - 'Conflict': This package is conflicted with the package stored on the server, none
     *  of them is the superset of the other one. In this case this package's data must be
     *  merged to the client's one together to make a superset package to continue
     * If server finds the related package, the returned value will be attached with the file name on the server and
     *  the md5 list to allow client side knows better about what's missing and which package is it relates to
     */
    @PostMapping("/register/check")
    fun registerCheck(@RequestBody queryVo: List<RegisterCheckVo>): ResponseEntity<List<RegisterCheckDto>> {
        return ResponseEntity.ok(filePendingService.check(queryVo))
    }

    /**
     * Start the process of uploading a package. This endpoint will first, check again the package's status and if the
     *  package is valid to be uploaded, a unique certificate would be returned. This is because Ginger chooses to
     *  separate the meta data maintaince and actual storage into two isolated pieces: the server here, doesn't have
     *  the ability to upload a package to the storage service.
     * However, if the package is wrong, an error message will be returned as a 500 response.
     *
     * @param queryVo full information about the package ready to be uploaded
     * @return a certificate of this upload request, meaning the client is able to upload the file to the actual
     *  storage service
     */
    @PostMapping("/register/initialize")
    fun registerInitialize(@RequestBody queryVo: RegisterPackageVo): ResponseEntity<RegisterInitializeDto> {
        return ResponseEntity.ok(filePendingService.initialize(queryVo))
    }

    @PostMapping("/register/confirm")
    fun registerConfirm(@RequestBody queryVo: RegisterConfirmVo): ResponseEntity<Unit> {
        return ResponseEntity.ok(filePendingService.confirm(queryVo))
    }

    /**
     * Cancel a pending regsiteration of a package. If the pending package has already been commited or not exists, an
     *  error will be returned.
     */
    @GetMapping("/register/cancel/{id}")
    fun registerCancel(@PathVariable("id") id: Int): ResponseEntity<Unit> {
        return ResponseEntity.ok(filePendingService.cancel(id))
    }

    @MustBePaged
    @PostMapping("/selectPendingFilesList")
    fun selectPendingFilesList(@RequestBody queryVo: QueryFilePendingVo): ResponseEntity<PageResponse<List<FilePending>>> {
        return ResponseEntity.ok(filePendingService.pageList(queryVo))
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
        reconcileRunService.run(ReconcileRunType.AUDIT_MISMATCH_FILES) {
            fileMismatchService.auditFiles()
        }
        return ResponseEntity.ok().build()
    }

    /**
     * Select all the file entries stored in server, only for internal data rebuild usage.
     */
    @GetMapping("/selectAll")
    fun selectAll(): ResponseEntity<List<FileEntryDto>> {
        return ResponseEntity.ok(service.selectAll())
    }

    /**
     * An variant of selectAll endpoint that returns the data in minimal form
     */
    @GetMapping("/minimalSelectAll")
    fun minimalSelectAll(): ResponseEntity<List<MinimalFileEntryDto>>  {
        return ResponseEntity.ok(service.minimalSelectAll())
    }

    @PostMapping("/update/imageFiles")
    fun updateImageFiles(@RequestBody updateVo: UpdateImageFilesVo): ResponseEntity<Unit> {
        service.updateImageFiles(updateVo)
        return ResponseEntity.ok().build()
    }

    /**
     * Delete all the files from storage that has no indexes in the server
     */
    @GetMapping("/deleteAllRedundantFiles")
    fun deleteAllRedundantFiles(): ResponseEntity<Unit> {
        reconcileRunService.run(ReconcileRunType.DELETE_MISMATCH_FILES) {
            fileMismatchService.deleteAllRedundantFiles()
        }
        return ResponseEntity.ok().build()
    }

    @GetMapping("/deleteAllAwaitPendings")
    fun deleteAllAwaitPendings(): ResponseEntity<Unit> {
        filePendingService.deleteAllAwaitPendings()
        return ResponseEntity.ok().build()
    }
}