package com.github.catizard.ginger.download

import com.github.catizard.ginger.download.service.DownloadService
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController

@RestController
@RequestMapping("/api/v1/download")
class DownloadController(private val service: DownloadService) {
    @GetMapping("/package/{md5}")
    fun queryPackage(@PathVariable md5: String): ResponseEntity<FileEntryDto> {
        val pkg = service.queryPackage(md5) ?: return ResponseEntity.notFound().build()
        return ResponseEntity.ok().body(pkg)
    }
}