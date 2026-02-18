package com.github.catizard.ginger.download.mapper

import org.apache.ibatis.annotations.*
import com.github.catizard.ginger.download.FileEntry

@Mapper
interface FileEntryMapper {
    @Select("SELECT * FROM file_entries WHERE FIND_IN_SET(#{md5}, md5s)")
    fun select(md5: String): List<FileEntry>
}