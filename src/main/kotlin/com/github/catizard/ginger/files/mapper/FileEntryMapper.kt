package com.github.catizard.ginger.files.mapper

import org.apache.ibatis.annotations.*
import com.github.catizard.ginger.files.FileEntry
import com.github.catizard.ginger.files.QueryFileEntryVo
import com.github.catizard.ginger.util.PageRequest

@Mapper
interface FileEntryMapper {
    fun selectCount(@Param("query") queryParam: QueryFileEntryVo): Int

    fun selectList(@Param("query") queryParam: QueryFileEntryVo, @Param("page") page: PageRequest? = queryParam.page): List<FileEntry>

    @Insert("""
        INSERT INTO file_entries (
            shard_md5, file_name, local_directory, file_size, directory_id, md5s
        ) VALUES (
            #{shardMD5}, #{fileName}, #{localDirectory}, #{fileSize}, #{directoryID}, #{md5s}
        )
    """)
    fun insert(fileEntry: FileEntry)

    fun delete(@Param("data") md5s: List<String>)
}