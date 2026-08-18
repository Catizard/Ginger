package com.github.catizard.ginger.table.service

import com.github.catizard.ginger.table.mapper.TableMissingDataMapper
import com.github.catizard.ginger.table.model.QueryTableMissingDataVo
import com.github.catizard.ginger.table.model.TableMissingData
import com.github.catizard.ginger.util.PageResponse
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional

@Service
class TableMissingDataService(
    private val mapper: TableMissingDataMapper,
) {

    @Transactional
    fun updateMissingSabuns() {
        val data = mapper.queryMissingSabuns()
        mapper.deleteMissingData()
        mapper.insertMissingData(data)
    }

    fun selectList(queryVo: QueryTableMissingDataVo): List<TableMissingData> {
        return mapper.selectList(queryVo)
    }

    fun pageList(queryVo: QueryTableMissingDataVo): PageResponse<List<TableMissingData>> {
        val dataList = mapper.selectList(queryVo)
        if (dataList.isEmpty()) return PageResponse(queryVo, 0, listOf())
        val count = mapper.selectDataCount()
        return PageResponse(queryVo, count, dataList)
    }
}