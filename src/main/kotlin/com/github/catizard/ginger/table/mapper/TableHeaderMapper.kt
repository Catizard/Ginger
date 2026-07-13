package com.github.catizard.ginger.table.mapper

import com.github.catizard.ginger.table.model.QueryTableHeaderVo
import com.github.catizard.ginger.table.model.SwitchTableFlagsVo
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

    /**
     * Recalculate diffcult table's data count and missing count, which is identical to the
     *  coverage of the table. Can be used as a batch update sql that updates all the tables
     *
     * TODO: Remove the batch update variant which is possibly locking up the whole table
     *
     * @param id The specified table's id, or null to update all table's coverage
     */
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

    /**
     * Update one header's bound tag id
     */
    fun updateTag(@Param("headerID") headerID: Int, @Param("tagID") tagID: Int)

    fun updateCategory(@Param("headerID") headerID: Int, @Param("categoryID") categoryID: Int)

    fun switchTableFlags(@Param("flags") flags: SwitchTableFlagsVo)
}