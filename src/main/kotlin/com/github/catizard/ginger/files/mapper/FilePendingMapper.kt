package com.github.catizard.ginger.files.mapper

import com.github.catizard.ginger.files.model.FilePending
import com.github.catizard.ginger.files.model.QueryFileEntryVo
import com.github.catizard.ginger.files.model.QueryFilePendingVo
import org.apache.ibatis.annotations.Mapper

@Mapper
interface FilePendingMapper {
    fun insert(entity: FilePending)

    fun selectCount(queryVo: QueryFilePendingVo): Int

    fun selectList(queryVo: QueryFilePendingVo): List<FilePending>

    fun findByID(id: Int): FilePending?

    fun markDone(id: Int)

    fun markCancel(id: Int)

    fun lockRow(id: Int)
}