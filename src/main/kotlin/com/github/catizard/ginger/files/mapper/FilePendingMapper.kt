package com.github.catizard.ginger.files.mapper

import com.github.catizard.ginger.files.model.FilePending
import com.github.catizard.ginger.files.model.QueryFileEntryVo
import com.github.catizard.ginger.files.model.QueryFilePendingVo
import com.github.catizard.ginger.util.PageRequest
import org.apache.ibatis.annotations.Mapper
import org.apache.ibatis.annotations.Param

@Mapper
interface FilePendingMapper {
    fun insert(entity: FilePending)

    fun selectCount(@Param("query") queryVo: QueryFilePendingVo): Int

    fun selectList(@Param("query") queryVo: QueryFilePendingVo, @Param("page") page: PageRequest? = queryVo.getPageRequest()): List<FilePending>

    fun findByID(id: Int): FilePending?

    fun markDone(id: Int)

    fun markCancel(id: Int)

    fun lockRow(id: Int)

    fun deleteAllAwaitPendings()
}