package com.github.catizard.ginger.song.service

import com.github.catizard.ginger.song.mapper.SongDataMapper
import com.github.catizard.ginger.song.model.QuerySongDataVo
import com.github.catizard.ginger.song.model.SongData
import org.springframework.stereotype.Service

@Service
class SongDataService(
    val mapper: SongDataMapper
) {
    fun selectList(queryVo: QuerySongDataVo): List<SongData> {
        return mapper.selectList(queryVo)
    }
}