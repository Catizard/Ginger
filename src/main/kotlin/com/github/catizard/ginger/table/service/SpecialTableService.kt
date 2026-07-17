package com.github.catizard.ginger.table.service

import com.github.catizard.ginger.table.mapper.SpecialTableMapper
import com.github.catizard.ginger.table.mapper.TableHeaderMapper
import com.github.catizard.ginger.table.model.DownloadableTableDataDto
import com.github.catizard.ginger.table.model.QuerySpecialTableVo
import com.github.catizard.ginger.table.model.QueryTableDataVo
import com.github.catizard.ginger.table.model.QueryTableHeaderVo
import com.github.catizard.ginger.table.model.SpecialTable
import com.github.catizard.ginger.table.model.SpecialTableDto
import com.github.catizard.ginger.table.model.TableHeaderDto
import org.springframework.stereotype.Service

@Service
class SpecialTableService(
    private val mapper: SpecialTableMapper,
    private val tableService: TableService
) {
    fun selectListWithFullInfo(queryParam: QuerySpecialTableVo): List<TableHeaderDto> {
        val specialTables = mapper.selectList(queryParam)
        val headerIDs = specialTables.map { st -> st.headerID }
        return tableService.selectHeaderListWithFullInfo(QueryTableHeaderVo(
            headerIDs = headerIDs
        ))
    }

    fun insert(insertParam: SpecialTable) {
        return mapper.insert(insertParam)
    }

    fun delete(id: Int) {
        return mapper.delete(id)
    }
}