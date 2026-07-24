package com.github.catizard.ginger.song.service

import com.github.catizard.ginger.files.model.FileEntryDto
import com.github.catizard.ginger.files.service.FilesService.Companion.DOWNLOAD_URL_BASE
import com.github.catizard.ginger.song.mapper.SongDataMapper
import com.github.catizard.ginger.song.model.QuerySongDataVo
import com.github.catizard.ginger.song.model.SongData
import com.github.catizard.ginger.util.PageResponse
import org.springframework.stereotype.Service

@Service
class SongDataService(
    val mapper: SongDataMapper
) {
    fun selectList(queryVo: QuerySongDataVo): List<SongData> {
        return mapper.selectList(queryVo)
    }

    fun pageList(queryVo: QuerySongDataVo): PageResponse<List<SongData>> {
        val songs = mapper.selectList(queryVo)
        val count = mapper.selectCount(queryVo)
        return PageResponse(queryVo, count, songs)
    }
}