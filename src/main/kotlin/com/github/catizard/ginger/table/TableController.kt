package com.github.catizard.ginger.table

import com.github.catizard.ginger.table.model.*
import com.github.catizard.ginger.table.service.TableMissingDataService
import com.github.catizard.ginger.table.service.TableService
import com.github.catizard.ginger.util.MustBePaged
import com.github.catizard.ginger.util.PageResponse
import com.github.catizard.ginger.util.RequiresAdminToken
import org.springframework.http.ResponseEntity
import org.springframework.scheduling.annotation.Async
import org.springframework.web.bind.annotation.*

/**
 * TableController serves for managing the difficult table data on server
 */
@RestController
@RequestMapping("/api/v1/table")
class TableController(
    private val service: TableService,
    private val missingDataService: TableMissingDataService,
) {

    /**
     * Create a difficult table by importing its URL
     */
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

    @GetMapping("/selectOneHeader/{id}")
    fun selectOneHeader(@PathVariable id: Int): ResponseEntity<TableHeaderDto> {
        val header = service.selectOneHeader(id) ?: return ResponseEntity.notFound().build()
        return ResponseEntity.ok(header)
    }

    /**
     * Returns a list of the difficult table headers on the server. The data returned have
     *  two extra modules' info: category and tag. The first splits the headers into multiple
     *  categories, and the latter is two hex-color strings that indicates the color for tag
     *  component's color in frontend.
     *
     * Considering the amount of the headers are very short, there's no pagination query
     *  endpoint of the headers.
     */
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
    @GetMapping("/sync/contents/{id}")
    fun syncContents(@PathVariable id: Int): ResponseEntity<Unit> {
        service.syncTableContent(id)
        return ResponseEntity.ok().build()
    }

    /**
     * Refresh all table's song_id
     *
     * Don't use it, it's too slow that locks the entire table!
     */
    @RequiresAdminToken
    @GetMapping("/syncAllTableSongID")
    fun syncSongID(): ResponseEntity<Unit> {
        service.syncAllTableSongID()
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

    @MustBePaged
    @PostMapping("/selectMissingDataList")
    fun selectMissingDataList(@RequestBody queryVo: QueryTableMissingDataVo): ResponseEntity<PageResponse<List<TableMissingData>>> {
        val response = missingDataService.selectList(queryVo)
        return ResponseEntity.ok(response)
    }

    @Async
    @RequiresAdminToken
    @GetMapping("/update/missingSabuns")
    fun updateMissingSabuns() {
        missingDataService.updateMissingSabuns()
    }
}