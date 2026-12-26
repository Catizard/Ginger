package com.github.catizard.ginger.resource.mapper

import com.github.catizard.ginger.resource.model.ResourceFile
import com.github.catizard.ginger.resource.model.QueryResourceFileVo
import com.github.catizard.ginger.util.PageRequest
import org.apache.ibatis.annotations.Mapper
import org.apache.ibatis.annotations.Param

@Mapper
interface ResourceFileMapper {
    fun insert(resourceFile: ResourceFile)

    fun update(resourceFile: ResourceFile)

    fun delete(@Param("id") id: Int)

    fun findByID(@Param("id") id: Int): ResourceFile?

    fun selectCount(@Param("query") query: QueryResourceFileVo): Int

    fun selectList(
        @Param("query") query: QueryResourceFileVo,
        @Param("page") page: PageRequest? = query.page
    ): List<ResourceFile>
}
