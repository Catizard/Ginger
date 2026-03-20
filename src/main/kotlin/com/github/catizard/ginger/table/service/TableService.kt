package com.github.catizard.ginger.table.service

import bms.table.DifficultyTableParser
import com.github.catizard.ginger.files.service.FilesService
import com.github.catizard.ginger.table.DownloadableTableDataDto
import com.github.catizard.ginger.table.QueryTableDataVo
import com.github.catizard.ginger.table.QueryTableHeaderVo
import com.github.catizard.ginger.table.TableData
import com.github.catizard.ginger.table.TableHeader
import com.github.catizard.ginger.table.TableImportVo
import com.github.catizard.ginger.table.TableLevelEntry
import com.github.catizard.ginger.table.mapper.TableMapper
import com.github.catizard.ginger.util.PageResponse
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional

@Service
class TableService(private val mapper: TableMapper) {
    @Transactional
    fun importTable(importVo: TableImportVo) {
        mapper.queryExistedHeader(importVo.url)?.let { header ->
            mapper.deleteTable(header.id)
        }
        val parser = DifficultyTableParser()
        val table = parser.parse(importVo.url)
        val header = TableHeader(table)
        mapper.insertHeader(header)
        val headerID = header.id
        table.elements.forEach { element ->
            val data = TableData(headerID, element)
            mapper.insertData(data)
        }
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

    fun syncAllTableCoverage() {
        mapper.syncAllTableCoverage()
    }

    fun queryMissingDataCount(queryVo: QueryTableDataVo): Int {
        return mapper.queryMissingDataCount(queryVo);
    }
}