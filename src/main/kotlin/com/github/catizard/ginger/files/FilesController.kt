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

@RestController
@RequestMapping("/api/v1/files")
class FilesController(private val service: FilesService) {

    @MustBePaged
    @PostMapping("/selectList")
    fun selectList(@RequestBody queryVo: QueryFileEntryVo): ResponseEntity<PageResponse<List<FileEntryDto>>> {
        val response = service.selectList(queryVo)
        return ResponseEntity.ok(response)
    }

    @GetMapping("/package/{md5}")
    fun queryPackage(@PathVariable md5: String): ResponseEntity<FileEntryDto> {
        val pkg = service.queryPackage(md5) ?: return ResponseEntity.notFound().build()
        return ResponseEntity.ok(pkg)
    }

    @GetMapping("/package/direct/{md5}")
    fun directDownloadPackage(@PathVariable md5: String): ResponseEntity<Void> {
        val pkg = service.queryPackage(md5) ?: return ResponseEntity.notFound().build()
        return ResponseEntity.status(HttpStatus.FOUND)
            .header(HttpHeaders.LOCATION, pkg.downloadURL)
            .build()
    }

    @RequiresAdminToken
    @PostMapping("/package/batch")
    fun queryPackageBatch(@RequestBody md5s: List<String>): ResponseEntity<List<FileEntryDto>> {
        if (md5s.isEmpty()) return ResponseEntity.ok(listOf())
        val pkgs = service.queryPackage(md5s) ?: listOf()
        return ResponseEntity.ok(pkgs)
    }

    @RequiresAdminToken
    @PostMapping("/register/package")
    fun registerPackage(@RequestBody queryVo: RegisterPackageVo): ResponseEntity<Unit> {
        service.registerPackage(queryVo)
        return ResponseEntity.ok().build()
    }

    @RequiresAdminToken
    @GetMapping("/health")
    fun health(): ResponseEntity<HealthReportDto> {
        return ResponseEntity.ok(service.health())
    }

    @RequiresAdminToken
    @PostMapping("/delete")
    fun delete(@RequestBody md5s: List<String>): ResponseEntity<Unit> {
        service.delete(md5s)
        return ResponseEntity.ok().build()
    }
}