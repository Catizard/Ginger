package com.github.catizard.ginger.table.mapper

import com.github.catizard.ginger.table.model.QueryTableHeaderVo
import com.github.catizard.ginger.table.model.TableHeader
import com.github.catizard.ginger.table.model.TableHeaderDto
import com.github.catizard.ginger.table.model.UpdateTableHeaderVo
import org.apache.ibatis.annotations.Mapper
import org.apache.ibatis.annotations.Param

@Mapper
interface TableHeaderMapper {
    fun insert(tableHeader: TableHeader)

    /**
     * Delete both a table's header and its contents
     */
    fun deleteTable(id: Int): Int

    fun syncTableCoverage(id: Int?)

    fun queryHeaderByID(id: Int): TableHeader?

    fun selectList(@Param("query") queryParam: QueryTableHeaderVo): List<TableHeader>

    fun selectCount(@Param("query") queryParam: QueryTableHeaderVo): Int

    fun queryExistedHeader(headerURL: String): TableHeader?

    /**
     * Query difficult table headers with full extra info, more specifically:
     *
     * - category, from table `table_category`
     * - tag, from table `color_tags`
     */
    fun selectListWithFullInfo(@Param("query") queryParam: QueryTableHeaderVo): List<TableHeaderDto>

    /**
     * Similar to selectHeaderListWithFullInfo, but query by one id
     */
    fun queryHeaderByIDWithFullInfo(id: Int): TableHeaderDto?

    fun update(@Param("param") updateParam: UpdateTableHeaderVo)
}