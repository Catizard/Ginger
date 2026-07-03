package com.github.catizard.ginger.schedule.service

import com.github.catizard.ginger.schedule.mapper.ScheduleLogMapper
import com.github.catizard.ginger.schedule.model.ScheduleLog
import com.github.catizard.ginger.table.model.QueryTableHeaderVo
import com.github.catizard.ginger.table.model.TableHeaderDto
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
    val mapper: ScheduleLogMapper,
    val tableService: TableService,
    val tableMissingDataService: TableMissingDataService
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
        logger.info { "Begin to sync all table data" }
        val headers = mutableListOf<TableHeaderDto>()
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

        headers.forEach { header ->
            logger.info { "Begin to sync ${header.name}'s data" }

            if (!header.selfhostFlag) {
                val syncContentLog = ScheduleLog.createSyncTableContentsLog(header.id)
                mapper.insert(syncContentLog)
                try {
                    tableService.syncTableContent(header.id, header.headerURL)
                    syncContentLog.markSuccess()
                } catch (ex: Exception) {
                    logger.error(ex) { "Failed to sync ${header.name}'s contents" }
                    syncContentLog.recordException(ex)
                }
                mapper.update(syncContentLog)
            }

            val syncSongIDLog = ScheduleLog.createSyncSongIDLog(header.id)
            mapper.insert(syncSongIDLog)
            try {
                tableService.syncSongID(header.id)
                syncSongIDLog.markSuccess()
            } catch (ex: Exception) {
                logger.error(ex) { "Failed to sync ${header.name}'s song id" }
                syncSongIDLog.recordException(ex)
            }
            mapper.update(syncSongIDLog)

            val syncCoverageLog = ScheduleLog.createSyncTableCoverageLog(header.id)
            mapper.insert(syncCoverageLog)
            try {
                tableService.syncCoverage(header.id)
                syncCoverageLog.markSuccess()
            } catch (ex: Exception) {
                logger.error(ex) { "Failed to refresh ${header.name}'s coverage" }
                syncCoverageLog.recordException(ex)
            }
            mapper.update(syncCoverageLog)

            logger.info { "End to sync ${header.name}'s data" }
        }

        logger.info { "Begin to update missing sabuns" }

        val recordMissingSabunsLog = ScheduleLog.createRecordMissingSabunsLog()
        mapper.insert(recordMissingSabunsLog)
        try {
            tableMissingDataService.updateMissingSabuns()
            recordMissingSabunsLog.markSuccess()
        } catch (ex: Exception) {
            logger.error(ex) { "Failed to query missing sabuns" }
            recordMissingSabunsLog.recordException(ex)
        }
        mapper.update(recordMissingSabunsLog)

        logger.info { "End to update missing sabuns" }
    }

    fun insert(log: ScheduleLog) {
        mapper.insert(log)
    }
}