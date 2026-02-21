package com.github.catizard.ginger.download

import com.github.catizard.ginger.download.service.DownloadService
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
@RequestMapping("/api/v1/files")
class DownloadController(private val service: DownloadService) {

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
}