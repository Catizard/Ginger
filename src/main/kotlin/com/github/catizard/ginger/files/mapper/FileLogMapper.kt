package com.github.catizard.ginger.files.mapper

import com.github.catizard.ginger.files.model.FileLog
import com.github.catizard.ginger.files.model.QueryFileLogVo
import com.github.catizard.ginger.util.PageRequest
import org.apache.ibatis.annotations.Mapper
import org.apache.ibatis.annotations.Param

@Mapper
interface FileLogMapper {
    fun insert(fileLog: FileLog)

    fun insertBatch(@Param("data") logs: List<FileLog>)

    fun selectList(@Param("query") query: QueryFileLogVo, @Param("page") page: PageRequest? = query.page): List<FileLog>

    fun selectCount(@Param("query") query: QueryFileLogVo): Int
}