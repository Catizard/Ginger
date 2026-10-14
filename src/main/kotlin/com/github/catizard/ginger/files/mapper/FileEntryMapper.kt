package com.github.catizard.ginger.files.mapper

import org.apache.ibatis.annotations.*
import com.github.catizard.ginger.files.model.FileEntry
import com.github.catizard.ginger.files.model.FileEntryOrderColumns
import com.github.catizard.ginger.files.model.MinimalFileEntryDto
import com.github.catizard.ginger.files.model.QueryFileEntryVo
import com.github.catizard.ginger.files.model.UpdateFileEntryVo
import com.github.catizard.ginger.files.model.UpdateImageFilesVo
import com.github.catizard.ginger.util.OrderDirection
import com.github.catizard.ginger.util.PageRequest

@Mapper
interface FileEntryMapper {
    fun selectCount(@Param("query") queryParam: QueryFileEntryVo): Int

    fun selectList(
        @Param("query") queryParam: QueryFileEntryVo,
        @Param("orderBy") orderBy: FileEntryOrderColumns? = null,
        @Param("orderDirection") orderDirection: OrderDirection? = null,
        @Param("page") page: PageRequest? = queryParam.page
    ): List<FileEntry>

    fun findByID(@Param("id") id: Int): FileEntry?

    fun insert(fileEntry: FileEntry)

    fun banPackage(@Param("id") id: Int, @Param("reason") reason: String)

    fun unbanPackage(@Param("id") id: Int)

    fun delete(@Param("id") id: Int)

    fun deleteBatch(@Param("ids") ids: List<Int>)

    fun updateAccessCount(@Param("id") id: Int)

    fun updateAccessCountBatch(@Param("ids") ids: List<Int>)

    /**
     * Update the basic meta information
     */
    fun update(@Param("param") updateParam: UpdateFileEntryVo)

    fun updateImageFiles(@Param("param") updateVo: UpdateImageFilesVo)

    fun selectAll(): List<FileEntry>

    fun minimalSelectAll(): List<MinimalFileEntryDto>
}