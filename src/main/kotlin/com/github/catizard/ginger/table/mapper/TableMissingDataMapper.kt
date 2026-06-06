package com.github.catizard.ginger.table.mapper

import com.github.catizard.ginger.table.model.TableData
import com.github.catizard.ginger.table.model.TableMissingData
import org.apache.ibatis.annotations.Delete
import org.apache.ibatis.annotations.Mapper
import org.apache.ibatis.annotations.Select

@Mapper
interface TableMissingDataMapper {
    @Select("SELECT * FROM table_missing_data")
    fun selectList(): List<TableMissingData>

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