package com.github.catizard.ginger.table.service

import bms.table.DifficultyTableParser
import com.github.catizard.ginger.cache.LR2IRCacheHistoryService
import com.github.catizard.ginger.files.service.FilesService
import com.github.catizard.ginger.table.model.DownloadableTableDataDto
import com.github.catizard.ginger.table.model.QueryTableDataVo
import com.github.catizard.ginger.table.model.QueryTableHeaderVo
import com.github.catizard.ginger.table.model.TableData
import com.github.catizard.ginger.table.model.TableHeader
import com.github.catizard.ginger.table.model.TableImportDataVo
import com.github.catizard.ginger.table.model.TableImportURLVo
import com.github.catizard.ginger.table.model.TableLevelEntry
import com.github.catizard.ginger.table.mapper.TableMapper
import com.github.catizard.ginger.table.model.TableCategory
import com.github.catizard.ginger.table.model.TableDataExportDto
import com.github.catizard.ginger.table.model.TableHeaderDto
import com.github.catizard.ginger.table.model.TableHeaderExportDto
import com.github.catizard.ginger.table.model.UpdateTableHeaderVo
import com.github.catizard.ginger.util.PageResponse
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import kotlin.collections.emptyList

@Service
class TableService(
    private val categoryService: TableCategoryService,
    private val mapper: TableMapper,
    private val lR2IRCacheHistoryService: LR2IRCacheHistoryService
) {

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

    /**
     * Sync one specified table's contents. This function will only compare sabuns' hash
     *  and level field. Other fields are not necessary to be updated.
     *
     * There're two possible changes:
     *
     * - A sabun that exists in remote, but not in database => should be inserted
     * - A sabun that exists in database's, but not in remote => should be deleted
     */
    @Transactional
    fun syncTableContent(id: Int, url: String) {
        val parser = DifficultyTableParser()
        val table = parser.parse(url)

        val want = table.elements.map { TableData(id, it) }
        val hand = mapper.selectDataList(QueryTableDataVo(headerID = id))

        val leveledWant = want.groupBy(TableData::level)
        val leveledHand = hand.groupBy(TableData::level)

        val insertCandidate = leveledWant.flatMap { (level, want) ->
            val hand = leveledHand[level].orEmpty()
            want.filter { hand.none { rhs -> it.hasSameHash(rhs) } }
        }

        val deleteCandidate = leveledHand.flatMap { (level, hand) ->
            val want = leveledWant[level].orEmpty()
            hand.filter { want.none { rhs -> it.hasSameHash(rhs) } }
        }

        if (insertCandidate.isNotEmpty()) {
            this.insertDataBatch(insertCandidate)
        }
        if (deleteCandidate.isNotEmpty()) {
            mapper.deleteDataBatch(deleteCandidate.map { it.id })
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

    fun selectHeaderList(queryVo: QueryTableHeaderVo): List<TableHeaderDto> {
        val entityList = mapper.selectHeaderList(queryVo)
        val categoryGroup = categoryService.selectList().associateBy(TableCategory::id)
        return entityList.map { header ->
            val category = categoryGroup[header.categoryID]
            val categoryName = category?.name ?: "Others"
            val categoryOrder = category?.orderIndex ?: -1
            TableHeaderDto(header, categoryName, categoryOrder)
        }.sortedWith { lhs, rhs ->
            when {
                lhs.categoryOrder != rhs.categoryOrder -> lhs.categoryOrder - rhs.categoryOrder
                else -> lhs.name.compareTo(rhs.name)
            }
        }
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

    fun updateHeader(updateParam: UpdateTableHeaderVo) {
        mapper.updateHeader(updateParam)
    }

    fun queryMissingDataCount(queryVo: QueryTableDataVo): Int {
        return mapper.queryMissingDataCount(queryVo);
    }

    fun exportHeaderMeta(id: Int): TableHeaderExportDto? {
        val header = mapper.queryHeaderByID(id) ?: return null
        return TableHeaderExportDto(header)
    }

    fun exportDataMeta(id: Int): List<TableDataExportDto>? {
        val data = mapper.selectDataList(QueryTableDataVo(headerID = id))
        if (data.isEmpty()) return null
        return data.map { TableDataExportDto(it) }
    }

    private fun insertDataBatch(data: List<TableData>) {
        data.chunked(50).filter { it.isNotEmpty() }.forEach { mapper.insertDataBatch(it) }
    }
}