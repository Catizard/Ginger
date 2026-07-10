package com.github.catizard.ginger.files

import com.github.catizard.ginger.files.service.FilesService
import com.github.catizard.ginger.util.MustBePaged
import com.github.catizard.ginger.util.PageResponse
import com.github.catizard.ginger.util.RequiresAdminToken
import org.springframework.http.HttpHeaders
import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController

/**
 * FilesController serves for managing the indexes of packages registered on server
 *
 * TODO: Add sha256 query point
 */
@RestController
@RequestMapping("/api/v1/files")
class FilesController(private val service: FilesService) {

    /**
     * Query the packages stored on server
     *
     * @apiNote this function will return an empty list if no package was being found, rather than a 404 response
     * @return a list of packages, the direct download link will be attached too
     */
    @MustBePaged
    @PostMapping("/selectList")
    fun selectList(@RequestBody queryVo: QueryFileEntryVo): ResponseEntity<PageResponse<List<FileEntryDto>>> {
        val response = service.selectList(queryVo)
        return ResponseEntity.ok(response)
    }

    /**
     * Query a meta data of a package by a sabun's md5. If multiple packages had the same sabun, one of them will be
     *  returned.
     *
     * @param md5 sabun's md5
     * @return 404 if package wasn't be found, otherwise a data object with a direct download link would be returned
     */
    @GetMapping("/package/{md5}")
    fun queryPackage(@PathVariable md5: String): ResponseEntity<FileEntryDto> {
        val pkg = service.queryPackage(md5) ?: return ResponseEntity.notFound().build()
        return ResponseEntity.ok(pkg)
    }

    /**
     * Query meta data of packages. Currently only for internal usage.
     *
     * @apiNote this endpoint can be very slow, the calling side must considers chunk its queries into batches.
     *  Otherwise, it's very easy to trigger the time wall of cloudflare that aborts the connection early
     * @param md5s md5 list of the querying sabuns
     *
     * TODO: Use async instead
     */
    @RequiresAdminToken
    @PostMapping("/package/batch")
    fun queryPackageBatch(@RequestBody md5s: List<String>): ResponseEntity<List<FileEntryDto>> {
        if (md5s.isEmpty()) return ResponseEntity.ok(listOf())
        val pkgs = service.queryPackage(md5s) ?: listOf()
        return ResponseEntity.ok(pkgs)
    }

    /**
     * Directly download a package by a sabun's md5. If multiple packages had the same sabun, one of them will be
     *  returned.
     *
     * @param md5 sabun's md5
     * @return 404 if package wasn't be found, otherwise a redirect response to the direct download link would be
     *  returned.
     */
    @GetMapping("/package/direct/{md5}")
    fun directDownloadPackage(@PathVariable md5: String): ResponseEntity<Void> {
        val pkg = service.queryPackage(md5) ?: return ResponseEntity.notFound().build()
        return ResponseEntity.status(HttpStatus.FOUND)
            .header(HttpHeaders.LOCATION, pkg.downloadURL)
            .build()
    }

    /**
     * Register a package. This endpoint doesn't upload the file onto the actual storage service: it only stores the
     *  index data of the package.
     *
     * TODO: Before uploading this, the internal toybox project must be updated with corresponding behavior change
     */
    @RequiresAdminToken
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
    @RequiresAdminToken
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
    @RequiresAdminToken
    @PostMapping("/delete")
    fun delete(@RequestBody md5s: List<String>): ResponseEntity<Unit> {
        service.delete(md5s)
        return ResponseEntity.ok().build()
    }

    @RequiresAdminToken
    @GetMapping("/delete/{id}")
    fun delete(@PathVariable id: Int): ResponseEntity<Unit> {
        service.delete(id)
        return ResponseEntity.ok().build()
    }
}