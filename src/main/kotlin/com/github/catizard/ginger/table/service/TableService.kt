package com.github.catizard.ginger.table.service

import bms.table.DifficultyTableParser
import com.github.catizard.ginger.cache.LR2IRCacheHistoryService
import com.github.catizard.ginger.files.service.FilesService
import com.github.catizard.ginger.table.mapper.TableDataMapper
import com.github.catizard.ginger.table.mapper.TableHeaderMapper
import com.github.catizard.ginger.table.model.*
import com.github.catizard.ginger.tags.mapper.ColorTagMapper
import com.github.catizard.ginger.util.PageResponse
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional

@Service
class TableService(
    private val headerMapper: TableHeaderMapper,
    private val dataMapper: TableDataMapper,
    private val lR2IRCacheHistoryService: LR2IRCacheHistoryService,
) {
    @Transactional
    fun importTable(importURLVo: TableImportURLVo) {
        headerMapper.queryExistedHeader(importURLVo.url)?.let { header ->
            headerMapper.deleteTable(header.id)
        }
        val parser = DifficultyTableParser()
        val table = parser.parse(importURLVo.url)
        val header = TableHeader(table)
        headerMapper.insert(header)
        val headerID = header.id
        val data = table.elements.map { TableData(headerID, it) }
        insertDataBatch(data)
    }

    @Transactional
    fun importTable(importDataVo: TableImportDataVo) {
        val header = importDataVo.header
        headerMapper.insert(header)
        val headerID = header.id
        val data = importDataVo.data
        data.forEach { data -> data.headerID = headerID }
        insertDataBatch(data)
    }

    @Transactional
    fun syncTableContent(id: Int) {
        val header = headerMapper.queryHeaderByID(id) ?: return
        if (header.headerURL.isEmpty()) return
        return syncTableContent(id, header.headerURL)
    }

    @Transactional
    fun syncTableContent(id: Int, url: String) {
        val parser = DifficultyTableParser()
        val table = parser.parse(url)

        val want = table.elements.map { TableData(id, it) }
        val hand = dataMapper.selectList(QueryTableDataVo(headerID = id))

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
            dataMapper.deleteDataBatch(deleteCandidate.map { it.id })
        }
    }

    @Transactional
    fun cleanHangingSongID() {
        dataMapper.cleanHangingSongID()
    }

    @Transactional
    fun syncSongID(id: Int?) {
        dataMapper.syncSongID(id)
    }

    fun selectLevelEntries(id: Int): List<TableLevelEntry> {
        val header = headerMapper.queryHeaderByID(id) ?: return emptyList()
        val levels = dataMapper.selectLevels(id)
        return levels.map { level ->
            TableLevelEntry(
                id,
                "${header.symbol}${level}",
                level
            )
        }.sortedWith { lhs, rhs ->
            val leftLevel = lhs.level
            val rightLevel = rhs.level
            val leftLevelAsInt = leftLevel.toIntOrNull()
            val rightLevelAsInt = rightLevel.toIntOrNull()
            if (leftLevelAsInt != null && rightLevelAsInt != null) {
                leftLevelAsInt - rightLevelAsInt
            } else {
                lhs.level.compareTo(rhs.level)
            }
        }
    }

    fun selectOneHeader(headerID: Int): TableHeaderDto? {
        return headerMapper.queryHeaderByIDWithFullInfo(headerID).also { it?.writeDefaultCategory() }
    }

    fun selectHeaderList(queryVo: QueryTableHeaderVo): List<TableHeader> {
        return headerMapper.selectList(queryVo)
    }

    fun selectHeaderListWithFullInfo(queryVo: QueryTableHeaderVo): List<TableHeaderDto> {
        return headerMapper.selectListWithFullInfo(queryVo)
            .also { it.forEach { header -> header.writeDefaultCategory() } }
    }

    fun selectDataList(queryVo: QueryTableDataVo): PageResponse<List<DownloadableTableDataDto>> {
        val dataList = dataMapper.selectList(queryVo)
        if (dataList.isEmpty()) return PageResponse(queryVo, 0,listOf())
        val count = dataMapper.selectCount(queryVo)
        dataList.filter { it.shardMD5 != "" }.forEach { it.downloadURL = FilesService.buildDownloadURL(it.directoryID, it.fileName) }
        return PageResponse(queryVo, count, dataList)
    }

    /**
     * Recalculate a table's coverage, more specifcially, it:
     *
     * - Updates song_id data of this table
     * - Update missing_count & data_count of this table
     */
    @Transactional
    fun recalculateTableCoverage(id: Int) {
        dataMapper.syncSongID(id)
        headerMapper.syncTableCoverage(id)
    }

    fun syncCoverage(id: Int?) {
        headerMapper.syncTableCoverage(id)
    }

    fun updateHeader(updateParam: UpdateTableHeaderVo) {
        headerMapper.update(updateParam)
    }

    fun queryMissingDataCount(queryVo: QueryTableDataVo): Int {
        return dataMapper.queryMissingDataCount(queryVo);
    }

    fun exportHeaderMeta(id: Int): TableHeaderExportDto? {
        val header = headerMapper.queryHeaderByID(id) ?: return null
        return TableHeaderExportDto(header)
    }

    fun exportDataMeta(id: Int): List<TableDataExportDto>? {
        val data = dataMapper.selectList(QueryTableDataVo(headerID = id))
        if (data.isEmpty()) return null
        return data.map { TableDataExportDto(it) }
    }

    fun deleteTable(id: Int) {
        headerMapper.deleteTable(id)
    }

    /**
     * Switch the flag fields on a specified table header
     */
    fun switchTableFlags(param: SwitchTableFlagsVo) {
        headerMapper.switchTableFlags(param)
    }

    private fun insertDataBatch(data: List<TableData>) {
        data.chunked(50).filter { it.isNotEmpty() }.forEach { dataMapper.insertBatch(it) }
    }
}