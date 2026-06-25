package com.github.catizard.ginger.song.mapper

import com.github.catizard.ginger.song.model.SongData
import org.apache.ibatis.annotations.Mapper
import org.apache.ibatis.annotations.Param

@Mapper
interface SongDataMapper {
    fun insertBatch(@Param("data") data: List<SongData>)
}