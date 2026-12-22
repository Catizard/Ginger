package com.github.catizard.ginger.dict.mapper

import com.github.catizard.ginger.dict.DictData
import com.github.catizard.ginger.dict.QueryDictDataVo
import com.github.catizard.ginger.util.PageRequest
import org.apache.ibatis.annotations.Mapper
import org.apache.ibatis.annotations.Param

@Mapper
interface DictDataMapper {
    fun insert(insert: DictData)

    fun selectCount(@Param("query") query: QueryDictDataVo): Int

    fun selectList(@Param("query") query: QueryDictDataVo, @Param("page") page: PageRequest? = query.page): List<DictData>

    fun delete(@Param("id") id: Int)
}