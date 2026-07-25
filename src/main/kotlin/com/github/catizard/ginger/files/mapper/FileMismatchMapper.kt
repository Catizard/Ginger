package com.github.catizard.ginger.files.mapper

import com.github.catizard.ginger.files.model.FileMismatch
import com.github.catizard.ginger.files.model.QueryFileMismatchVo
import org.apache.ibatis.annotations.Mapper
import org.apache.ibatis.annotations.Param

@Mapper
interface FileMismatchMapper {
    fun insert(entity: FileMismatch)

    fun insertBatch(@Param("data") entities: List<FileMismatch>)

    fun selectList(@Param("query") query: QueryFileMismatchVo): List<FileMismatch>

    fun selectCount(@Param("query") query: QueryFileMismatchVo): Int

    fun deleteAll()
}