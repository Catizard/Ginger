package com.github.catizard.ginger.table

import com.github.catizard.ginger.table.model.DownloadableTableDataDto
import com.github.catizard.ginger.table.model.QueryTableDataVo
import com.github.catizard.ginger.table.model.QueryTableHeaderVo
import com.github.catizard.ginger.table.model.TableAppendDataVo
import com.github.catizard.ginger.table.model.TableData
import com.github.catizard.ginger.table.model.TableDataExportDto
import com.github.catizard.ginger.table.model.TableHeader
import com.github.catizard.ginger.table.model.TableHeaderDto
import com.github.catizard.ginger.table.model.TableHeaderExportDto
import com.github.catizard.ginger.table.model.TableImportDataVo
import com.github.catizard.ginger.table.model.TableImportURLVo
import com.github.catizard.ginger.table.model.TableLevelEntry
import com.github.catizard.ginger.table.model.UpdateTableHeaderVo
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
    @PostMapping("/import/url")
    fun importTable(@RequestBody importVo: TableImportURLVo): ResponseEntity<Unit> {
        service.importTable(importVo)
        return ResponseEntity.ok().build()
    }

    @RequiresAdminToken
    @PostMapping("/import/data")
    fun importTable(@RequestBody importVo: TableImportDataVo): ResponseEntity<Unit> {
        service.importTable(importVo)
        return ResponseEntity.ok().build()
    }

    @RequiresAdminToken
    @PostMapping("/append/data")
    fun appendTableData(@RequestBody appendDataVo: TableAppendDataVo): ResponseEntity<Unit> {
        TODO()
    }

    @PostMapping("/selectHeaderList")
    fun selectHeaderList(@RequestBody queryVo: QueryTableHeaderVo): ResponseEntity<List<TableHeaderDto>> {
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
    @GetMapping("/sync/coverage/{id}")
    fun syncCoverage(@PathVariable id: Int): ResponseEntity<Unit> {
        service.syncCoverage(id)
        return ResponseEntity.ok().build()
    }

    @RequiresAdminToken
    @GetMapping("/syncAllTableCoverage")
    fun syncAllTableCoverage(): ResponseEntity<Unit> {
        service.syncAllTableCoverage()
        return ResponseEntity.ok().build()
    }

    @RequiresAdminToken
    @PostMapping("/update/header")
    fun updateHeaders(@RequestBody updateParam: UpdateTableHeaderVo): ResponseEntity<Unit> {
        service.updateHeader(updateParam)
        return ResponseEntity.ok().build()
    }

    @GetMapping("/meta/header/{id}.json")
    fun exportHeaderMeta(@PathVariable id: Int): ResponseEntity<TableHeaderExportDto> {
        val header = service.exportHeaderMeta(id) ?: return ResponseEntity.notFound().build()
        return ResponseEntity.ok(header)
    }

    @GetMapping("/meta/data/{id}.json")
    fun exportDataMeta(@PathVariable id: Int): ResponseEntity<List<TableDataExportDto>> {
        val data = service.exportDataMeta(id) ?: return ResponseEntity.notFound().build()
        return ResponseEntity.ok(data)
    }
}