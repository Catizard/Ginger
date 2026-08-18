package com.github.catizard.ginger.admin.controller

import com.github.catizard.ginger.reconcile.ReconcileRunService
import com.github.catizard.ginger.reconcile.ReconcileRunType
import com.github.catizard.ginger.table.model.*
import com.github.catizard.ginger.table.service.TableMissingDataService
import com.github.catizard.ginger.table.service.TableService
import org.springframework.http.ResponseEntity
import org.springframework.scheduling.annotation.Async
import org.springframework.web.bind.annotation.*

@RestController
@RequestMapping("/api/v1/admin/table")
class AdminTableController(
    private val service: TableService,
    private val reconcileRunService: ReconcileRunService,
    private val missingDataService: TableMissingDataService,
) {
    /**
     * Create a difficult table by importing its URL
     */
    @PostMapping("/import/url")
    fun importTable(@RequestBody importVo: TableImportURLVo): ResponseEntity<Unit> {
        service.importTable(importVo)
        return ResponseEntity.ok().build()
    }

    /**
     * Create a difficult table based on the data passed in
     */
    @PostMapping("/import/data")
    fun importTable(@RequestBody importVo: TableImportDataVo): ResponseEntity<Unit> {
        service.importTable(importVo)
        return ResponseEntity.ok().build()
    }

    /**
     * Recalculate a table's coverage. After calling this function, the data count & missing
     *  count of the specified table will be refreshed, which is identical to the coverage
     *  of this table
     */
    @GetMapping("/recalculate/coverage/{id}")
    fun recalculateTableCoverage(@PathVariable id: Int): ResponseEntity<Unit> {
        service.recalculateTableCoverage(id)
        return ResponseEntity.ok().build()
    }

    @GetMapping("/sync/contents/{id}")
    fun syncContents(@PathVariable id: Int): ResponseEntity<Unit> {
        reconcileRunService.run(ReconcileRunType.SYNC_TABLE_CONTENTS) {
            service.syncTableContent(id)
        }
        return ResponseEntity.ok().build()
    }

    @GetMapping("/syncAllTableSongID")
    fun syncAllTableSongID(): ResponseEntity<Unit> {
        reconcileRunService.run(ReconcileRunType.SYNC_SONG_ID) {
            service.syncSongID(null)
        }
        return ResponseEntity.ok().build()
    }

    @GetMapping("/syncAllTableCoverage")
    fun syncAllTableCoverage(): ResponseEntity<Unit> {
        reconcileRunService.run(ReconcileRunType.SYNC_TABLE_CONTENTS) {
            service.syncCoverage(null)
        }
        return ResponseEntity.ok().build()
    }

    @PostMapping("/update/header")
    fun updateHeaders(@RequestBody updateParam: UpdateTableHeaderVo): ResponseEntity<Unit> {
        service.updateHeader(updateParam)
        return ResponseEntity.ok().build()
    }

    @Async
    @GetMapping("/update/missingSabuns")
    fun updateMissingSabuns() {
        reconcileRunService.run(ReconcileRunType.UPDATE_MISSING_SABUNS) {
            missingDataService.updateMissingSabuns()
        }
    }

    /**
     * Delete a difficult table
     */
    @GetMapping("/delete/{id}")
    fun deleteTable(@PathVariable("id") id: Int): ResponseEntity<Unit> {
        service.deleteTable(id)
        return ResponseEntity.ok().build()
    }

    /**
     * Switch the flag fields of a difficult table
     */
    @PostMapping("/switchFlags")
    fun switchTableFlags(@RequestBody param: SwitchTableFlagsVo): ResponseEntity<Unit> {
        service.switchTableFlags(param)
        return ResponseEntity.ok().build()
    }

    @PostMapping("/selectAllMissingData")
    fun selectAllMissingData(@RequestBody queryVo: QueryTableMissingDataVo): ResponseEntity<List<TableMissingData>> {
        val data = missingDataService.selectList(queryVo)
        return ResponseEntity.ok(data)
    }
}