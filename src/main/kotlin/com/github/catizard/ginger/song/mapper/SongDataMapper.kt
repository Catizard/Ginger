package com.github.catizard.ginger.song.mapper

import com.github.catizard.ginger.song.model.QuerySongDataVo
import com.github.catizard.ginger.song.model.SongData
import org.apache.ibatis.annotations.Mapper
import org.apache.ibatis.annotations.Param

@Mapper
interface SongDataMapper {
    fun insertBatch(@Param("data") data: List<SongData>)

    fun selectList(@Param("query") query: QuerySongDataVo): List<SongData>

    fun selectCount(@Param("query") query: QuerySongDataVo): Long

    fun deleteByEntryID(@Param("id") id: Int)

    fun deleteByEntryIDs(@Param("ids") ids: List<Int>)
}