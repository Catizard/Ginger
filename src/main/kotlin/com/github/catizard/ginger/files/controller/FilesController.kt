package com.github.catizard.ginger.files.controller

import com.github.catizard.ginger.files.model.FileEntryDto
import com.github.catizard.ginger.files.model.FileLog
import com.github.catizard.ginger.files.model.QueryFileEntryVo
import com.github.catizard.ginger.files.model.QueryFileLogVo
import com.github.catizard.ginger.files.service.FileLogService
import com.github.catizard.ginger.files.service.FilesService
import com.github.catizard.ginger.ip.IPHelper
import com.github.catizard.ginger.util.MustBePaged
import com.github.catizard.ginger.util.PageResponse
import jakarta.servlet.http.HttpServletRequest
import org.springframework.http.HttpHeaders
import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RequestParam
import org.springframework.web.bind.annotation.RestController

/**
 * FilesController serves for managing the indexes of packages registered on server
 *
 * TODO: Add sha256 query point
 */
@RestController
@RequestMapping("/api/v1/files")
class FilesController(
    private val service: FilesService,
    private val fileLogService: FileLogService,
    private val ipHelper: IPHelper
) {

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

    @MustBePaged
    @PostMapping("/selectLogList")
    fun selectLogList(@RequestBody queryVo: QueryFileLogVo): ResponseEntity<PageResponse<List<FileLog>>> {
        val response = fileLogService.selectList(queryVo)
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
    fun queryPackage(
        @PathVariable md5: String,
        @RequestParam("useCom", defaultValue = "false") useCom: Boolean
    ): ResponseEntity<FileEntryDto> {
        val pkg = service.queryPackage(md5, useCom) ?: return ResponseEntity.notFound().build()
        return ResponseEntity.ok(pkg)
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
    fun directDownloadPackage(
        @PathVariable md5: String,
        @RequestParam("useCom", defaultValue = "false") useCom: Boolean,
    ): ResponseEntity<Void> {
        val pkg = service.queryPackage(md5, useCom) ?: return ResponseEntity.notFound().build()
        return ResponseEntity.status(HttpStatus.FOUND)
            .header(HttpHeaders.LOCATION, pkg.downloadURL)
            .build()
    }
}