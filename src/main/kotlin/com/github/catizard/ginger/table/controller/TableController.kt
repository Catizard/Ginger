package com.github.catizard.ginger.table.controller

import com.github.catizard.ginger.table.model.DownloadableTableDataDto
import com.github.catizard.ginger.table.model.QueryTableDataVo
import com.github.catizard.ginger.table.model.QueryTableHeaderVo
import com.github.catizard.ginger.table.model.QueryTableMissingDataVo
import com.github.catizard.ginger.table.model.TableDataExportDto
import com.github.catizard.ginger.table.model.TableHeader
import com.github.catizard.ginger.table.model.TableHeaderDto
import com.github.catizard.ginger.table.model.TableHeaderExportDto
import com.github.catizard.ginger.table.model.TableLevelEntry
import com.github.catizard.ginger.table.model.TableMissingData
import com.github.catizard.ginger.table.service.TableMissingDataService
import com.github.catizard.ginger.table.service.TableService
import com.github.catizard.ginger.util.MustBePaged
import com.github.catizard.ginger.util.PageResponse
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController

/**
 * TableController serves for managing the difficult table data on server
 */
@RestController
@RequestMapping("/api/v1/table")
class TableController(
    private val service: TableService,
    private val missingDataService: TableMissingDataService,
) {
    @GetMapping("/selectOneHeader/{id}")
    fun selectOneHeader(@PathVariable id: Int): ResponseEntity<TableHeaderDto> {
        val header = service.selectOneHeader(id) ?: return ResponseEntity.notFound().build()
        return ResponseEntity.ok(header)
    }

    /**
     * Returns a list of the difficult table headers on the server. Considering the amount of the headers are very
     *  short, there's no pagination query endpoint of the headers.
     */
    @PostMapping("/selectHeaderList")
    fun selectHeaderList(@RequestBody queryVo: QueryTableHeaderVo): ResponseEntity<List<TableHeader>> {
        val headers = service.selectHeaderList(queryVo)
        return ResponseEntity.ok(headers)
    }

    /**
     * Extension of endpoint selectHeaderList. The data returned have two extra modules' info: category and tag. The
     *  first splits the headers into multiple categories, and the latter is two hex-color strings that indicates the
     *  color of the tag component's color in frontend.
     */
    @PostMapping("/selectHeaderListWithFullInfo")
    fun selectHeaderListWithFullInfo(@RequestBody queryVo: QueryTableHeaderVo): ResponseEntity<List<TableHeaderDto>> {
        val headers = service.selectHeaderListWithFullInfo(queryVo)
        return ResponseEntity.ok(headers)
    }

    /**
     * Query one header's level folders
     */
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
}