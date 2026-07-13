package com.github.catizard.ginger.table.mapper

import com.github.catizard.ginger.table.model.InsertTableCategoryVo
import com.github.catizard.ginger.table.model.QueryTableCategoryVo
import com.github.catizard.ginger.table.model.TableCategory
import com.github.catizard.ginger.table.model.UpdateSortsVo
import com.github.catizard.ginger.table.model.UpdateTableCategoryVo
import org.apache.ibatis.annotations.Insert
import org.apache.ibatis.annotations.Mapper
import org.apache.ibatis.annotations.Options
import org.apache.ibatis.annotations.Param
import org.apache.ibatis.annotations.Select
import org.apache.ibatis.annotations.Update

@Mapper
interface TableCategoryMapper {
    fun insert(tableCategory: TableCategory)

    fun update(@Param("param") param: UpdateTableCategoryVo)

    fun updateSorts(@Param("params") params: List<UpdateSortsVo>)

    fun selectList(@Param("query") query: QueryTableCategoryVo): List<TableCategory>

    fun delete(@Param("id") id: Int)

    fun findByID(@Param("id") id: Int): TableCategory?
}