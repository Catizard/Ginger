package com.github.catizard.ginger.download.mapper

import org.apache.ibatis.annotations.*
import com.github.catizard.ginger.download.FileEntry
import com.github.catizard.ginger.download.QueryFileEntryVo
import com.github.catizard.ginger.util.PageRequest

@Mapper
interface FileEntryMapper {
    fun selectCount(@Param("query") queryParam: QueryFileEntryVo): Int

    fun selectList(@Param("query") queryParam: QueryFileEntryVo, @Param("page") page: PageRequest? = queryParam.page): List<FileEntry>
}