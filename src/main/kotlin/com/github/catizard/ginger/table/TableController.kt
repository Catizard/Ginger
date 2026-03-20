package com.github.catizard.ginger.table

import com.github.catizard.ginger.table.service.TableService
import com.github.catizard.ginger.util.MustBePaged
import com.github.catizard.ginger.util.PageResponse
import com.github.catizard.ginger.util.RequiresAdminToken
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController

@RestController
@RequestMapping("/api/v1/table")
class TableController(private val service: TableService) {

    @RequiresAdminToken
    @PostMapping("/import")
    fun importTable(@RequestBody importVo: TableImportVo): ResponseEntity<Unit> {
        service.importTable(importVo)
        return ResponseEntity.ok().build()
    }

    @PostMapping("/selectHeaderList")
    fun selectHeaderList(@RequestBody queryVo: QueryTableHeaderVo): ResponseEntity<List<TableHeader>> {
        val headers = service.selectHeaderList(queryVo)
        return ResponseEntity.ok(headers)
    }

    @GetMapping("/selectLevelEntries/{id}")
    fun selectLevelEntries(@PathVariable id: Int): ResponseEntity<List<TableLevelEntry>> {
        val entries = service.selectLevelEntries(id)
        return ResponseEntity.ok(entries)
    }

    @MustBePaged
    @PostMapping("/selectDataList")
    fun selectDataList(@RequestBody queryVo: QueryTableDataVo): ResponseEntity<PageResponse<List<DownloadableTableDataDto>>> {
        val response = service.selectDataList(queryVo)
        return ResponseEntity.ok(response)
    }

    @RequiresAdminToken
    @GetMapping("/syncAllTableCoverage")
    fun syncAllTableCoverage(): ResponseEntity<Unit> {
        service.syncAllTableCoverage()
        return ResponseEntity.ok().build()
    }
}