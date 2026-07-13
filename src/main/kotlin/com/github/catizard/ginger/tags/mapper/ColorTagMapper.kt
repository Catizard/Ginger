package com.github.catizard.ginger.tags.mapper

import com.github.catizard.ginger.tags.ColorTag
import com.github.catizard.ginger.tags.QueryColorTagVo
import com.github.catizard.ginger.tags.UpdateColorTagVo
import org.apache.ibatis.annotations.Mapper
import org.apache.ibatis.annotations.Param

@Mapper
interface ColorTagMapper {
    fun selectCount(@Param("query") queryParam: QueryColorTagVo): Int

    fun selectList(@Param("query") queryParam: QueryColorTagVo): List<ColorTag>

    fun findByID(@Param("id") id: Int): ColorTag?

    fun insert(colorTags: ColorTag)

    fun update(@Param("param") updateParam: UpdateColorTagVo)

    fun delete(id: Int)
}