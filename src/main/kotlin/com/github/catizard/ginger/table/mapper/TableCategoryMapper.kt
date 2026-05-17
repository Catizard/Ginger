package com.github.catizard.ginger.table.mapper

import com.github.catizard.ginger.table.model.TableCategory
import com.github.catizard.ginger.table.model.UpdateSortsVo
import org.apache.ibatis.annotations.Insert
import org.apache.ibatis.annotations.Mapper
import org.apache.ibatis.annotations.Options
import org.apache.ibatis.annotations.Param
import org.apache.ibatis.annotations.Select
import org.apache.ibatis.annotations.Update

@Mapper
interface TableCategoryMapper {
    @Insert("""
        INSERT INTO table_category (
            name, order_index
        ) VALUES (
            #{name}, #{orderIndex}
        )
    """)
    @Options(useGeneratedKeys = true, keyProperty = "id")
    fun insert(tableCategory: TableCategory)

    fun updateSorts(@Param("params") params: List<UpdateSortsVo>)

    fun selectList(): List<TableCategory>
}