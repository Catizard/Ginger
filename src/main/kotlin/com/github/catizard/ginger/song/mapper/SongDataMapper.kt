package com.github.catizard.ginger.song.mapper

import com.github.catizard.ginger.song.model.MinimalSongDataDto
import com.github.catizard.ginger.song.model.QuerySongDataVo
import com.github.catizard.ginger.song.model.SongData
import com.github.catizard.ginger.song.model.UpdateSongDataVo
import com.github.catizard.ginger.util.PageRequest
import org.apache.ibatis.annotations.Mapper
import org.apache.ibatis.annotations.Param

@Mapper
interface SongDataMapper {
    fun insertBatch(@Param("data") data: List<SongData>)

    fun selectList(@Param("query") query: QuerySongDataVo, @Param("page") page: PageRequest? = query.page): List<SongData>

    fun selectCount(@Param("query") query: QuerySongDataVo): Int

    fun deleteByEntryID(@Param("id") id: Int)

    fun deleteByEntryIDs(@Param("ids") ids: List<Int>)

    /**
     * Update the meta information
     */
    fun update(@Param("param") updateParam: UpdateSongDataVo)

    fun selectMinimalList(): List<MinimalSongDataDto>
}