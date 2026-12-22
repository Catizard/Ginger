package com.github.catizard.ginger.dict.mapper

import com.github.catizard.ginger.dict.DictType
import com.github.catizard.ginger.dict.QueryDictTypeVo
import com.github.catizard.ginger.util.PageRequest
import org.apache.ibatis.annotations.Mapper
import org.apache.ibatis.annotations.Param

@Mapper
interface DictTypeMapper {
    fun insert(insert: DictType)

    fun selectCount(@Param("query") query: QueryDictTypeVo): Int

    fun selectList(
        @Param("query") query: QueryDictTypeVo,
        @Param("page") page: PageRequest? = query.page
    ): List<DictType>

    fun delete(@Param("id") id: Int)
}