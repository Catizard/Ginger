package com.github.catizard.ginger.table.mapper

import com.github.catizard.ginger.table.model.QuerySpecialTableVo
import com.github.catizard.ginger.table.model.SpecialTable
import com.github.catizard.ginger.table.model.SpecialTableDto
import org.apache.ibatis.annotations.Mapper
import org.apache.ibatis.annotations.Param

@Mapper
interface SpecialTableMapper {
    fun insert(insert: SpecialTable)

    fun delete(id: Int)

    fun selectList(@Param("query") query: QuerySpecialTableVo): List<SpecialTable>
}