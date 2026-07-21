package com.github.catizard.ginger.files.mapper

import org.apache.ibatis.annotations.*
import com.github.catizard.ginger.files.model.FileEntry
import com.github.catizard.ginger.files.model.QueryFileEntryVo
import com.github.catizard.ginger.util.PageRequest

@Mapper
interface FileEntryMapper {
    fun selectCount(@Param("query") queryParam: QueryFileEntryVo): Int

    fun selectList(@Param("query") queryParam: QueryFileEntryVo, @Param("page") page: PageRequest? = queryParam.page): List<FileEntry>

    fun findByID(@Param("id") id: Int): FileEntry?

    fun insert(fileEntry: FileEntry)

    fun delete(@Param("id") id: Int)

    fun deleteBatch(@Param("ids") ids: List<Int>)
}