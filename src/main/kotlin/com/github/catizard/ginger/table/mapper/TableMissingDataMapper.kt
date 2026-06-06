package com.github.catizard.ginger.table.mapper

import com.github.catizard.ginger.table.model.QueryTableMissingDataVo
import com.github.catizard.ginger.table.model.TableMissingData
import com.github.catizard.ginger.util.PageRequest
import org.apache.ibatis.annotations.Delete
import org.apache.ibatis.annotations.Mapper
import org.apache.ibatis.annotations.Param
import org.apache.ibatis.annotations.Select

@Mapper
interface TableMissingDataMapper {
    fun selectList(@Param("query") queryParam: QueryTableMissingDataVo, @Param("page") page: PageRequest? = queryParam.page): List<TableMissingData>

    fun insertMissingData(data: List<TableMissingData>)

    @Delete("""
        DELETE FROM table_missing_data
    """)
    fun deleteMissingData()

    @Select("""
        SELECT count(1)
        FROM table_missing_data
    """)
    fun selectDataCount(): Int

    fun queryMissingSabuns(): List<TableMissingData>
}