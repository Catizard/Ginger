package com.github.catizard.ginger.schedule.service

import com.github.catizard.ginger.reconcile.ReconcileRunService
import com.github.catizard.ginger.reconcile.ReconcileRunType
import com.github.catizard.ginger.table.model.QueryTableHeaderVo
import com.github.catizard.ginger.table.model.TableHeader
import com.github.catizard.ginger.table.service.TableMissingDataService
import com.github.catizard.ginger.table.service.TableService
import io.github.oshai.kotlinlogging.KotlinLogging
import org.springframework.scheduling.annotation.Scheduled
import org.springframework.stereotype.Service

/**
 * Configuring the schedule tasks for table module
 */
@Service
class TableScheduleService(
    val tableService: TableService,
    val tableMissingDataService: TableMissingDataService,
    val reconcileRunService: ReconcileRunService
) {
    companion object {
        private val logger = KotlinLogging.logger {}
    }

    /**
     * Sync all table's contents and its coverage. A table can be failed to sync contents but it won't affect the
     *  process of recalculating its coverage and other tables' process.
     * After all table's contents are synced. The missing sabuns list will be updated.
     */
    @Scheduled(cron = "0 0 0 * * ?")
    fun syncTableData() {
        // 1) sync each table's contents: what's inside this table
        logger.info { "Begin to sync all table data" }
        val headers = mutableListOf<TableHeader>()
        try {
            headers.addAll(tableService.selectHeaderList(QueryTableHeaderVo()))
        } catch (ex: Exception) {
            logger.error(ex) { "Failed to query table list, aborting table sync process" }
            return
        }

        if (headers.isEmpty()) {
            logger.info { "No table header found, skipping table sync process" }
            return
        }

        headers.filter { !it.selfhostFlag}.forEach { header ->
            logger.info { "Begin to sync ${header.name}'s data" }
            try {
                reconcileRunService.run(ReconcileRunType.SYNC_TABLE_CONTENTS) {
                    tableService.syncTableContent(header.id, header.headerURL)
                }
            } catch (ex: Exception) {
                logger.error(ex) { "Failed to sync table: ${header.name}'s contents" }
            }
            logger.info { "End syncing ${header.name}'s data" }
        }

        // 2) Rebuild all table's song_id, we first clear the hanging data and then updating the missing ones
        logger.info { "Begin to clean all hanging song_id" }
        try {
            reconcileRunService.run(ReconcileRunType.CLEAN_HANGING_SONG_ID) {
                tableService.cleanHangingSongID()
            }
        } catch (ex: Exception) {
            logger.error(ex) { "Failed to clean hanging song id" }
        }
        logger.info { "End cleaning all hanging song id" }

        logger.info { "Begin to sync all table's song id" }
        try {
            reconcileRunService.run(ReconcileRunType.SYNC_SONG_ID) {
                tableService.syncSongID(null)
            }
        } catch (ex: Exception) {
            logger.error(ex) { "Failed to sync all table's song id" }
        }
        logger.info { "End syncing all table's song id" }

        // 3) Refresh all table's coverage
        logger.info { "Begining to refresh all table's coverage" }
        try {
            reconcileRunService.run(ReconcileRunType.SYNC_TABLE_COVERAGE) {
                tableService.syncCoverage(null)
            }
        } catch (ex: Exception) {
            logger.error(ex) { "Failed to refresh all table's coverage" }
        }
        logger.info { "End syncing all table's coverage" }

        // 4) Rebuild missing sabuns
        logger.info { "Begin to update missing sabuns" }
        try {
            reconcileRunService.run(ReconcileRunType.UPDATE_MISSING_SABUNS) {
                tableMissingDataService.updateMissingSabuns()
            }
        } catch (ex: Exception) {
            logger.error(ex) { "Failed to update missing sabuns" }
        }
        logger.info { "End updating missing sabuns" }
    }
}