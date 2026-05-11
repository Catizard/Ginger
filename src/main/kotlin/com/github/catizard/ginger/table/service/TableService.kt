package com.github.catizard.ginger.table.service

import bms.table.DifficultyTableParser
import com.github.catizard.ginger.files.service.FilesService
import com.github.catizard.ginger.table.DownloadableTableDataDto
import com.github.catizard.ginger.table.QueryTableDataVo
import com.github.catizard.ginger.table.QueryTableHeaderVo
import com.github.catizard.ginger.table.TableData
import com.github.catizard.ginger.table.TableHeader
import com.github.catizard.ginger.table.TableImportDataVo
import com.github.catizard.ginger.table.TableImportURLVo
import com.github.catizard.ginger.table.TableLevelEntry
import com.github.catizard.ginger.table.mapper.TableMapper
import com.github.catizard.ginger.util.PageResponse
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional

@Service
class TableService(private val mapper: TableMapper) {

    @Transactional
    fun importTable(importURLVo: TableImportURLVo) {
        mapper.queryExistedHeader(importURLVo.url)?.let { header ->
            mapper.deleteTable(header.id)
        }
        val parser = DifficultyTableParser()
        val table = parser.parse(importURLVo.url)
        val header = TableHeader(table)
        mapper.insertHeader(header)
        val headerID = header.id
        val data = table.elements.map { TableData(headerID, it) }
        insertDataBatch(data)
    }

    @Transactional
    fun importTable(importDataVo: TableImportDataVo) {
        val header = importDataVo.header
        mapper.insertHeader(header)
        val headerID = header.id
        val data = importDataVo.data
        data.forEach { data -> data.headerID = headerID }
        insertDataBatch(data)
    }

    fun selectLevelEntries(id: Int): List<TableLevelEntry> {
        val header = mapper.queryHeaderByID(id) ?: return emptyList()
        val levels = mapper.selectLevels(id)
        return levels.map { level ->
            TableLevelEntry(
                id,
                "${header.symbol}${level}",
                level
            )
        }
    }

    fun selectHeaderList(queryVo: QueryTableHeaderVo): List<TableHeader> {
        return mapper.selectHeaderList(queryVo)
    }

    fun selectDataList(queryVo: QueryTableDataVo): PageResponse<List<DownloadableTableDataDto>> {
        val dataList = mapper.selectDataList(queryVo)
        if (dataList.isEmpty()) return PageResponse(queryVo, 0,listOf())
        val count = mapper.selectDataCount(queryVo)
        dataList.forEach { data -> data.downloadURL = FilesService.buildDownloadURL(data.directoryID, data.fileName) }
        return PageResponse(queryVo, count, dataList)
    }

    fun syncCoverage(id: Int) {
        mapper.syncTableCoverage(id)
    }

    fun syncAllTableCoverage() {
        mapper.syncTableCoverage(null)
    }

    fun queryMissingDataCount(queryVo: QueryTableDataVo): Int {
        return mapper.queryMissingDataCount(queryVo);
    }

    private fun insertDataBatch(data: List<TableData>) {
        data.chunked(50).forEach { mapper.insertDataBatch(it) }
    }
}