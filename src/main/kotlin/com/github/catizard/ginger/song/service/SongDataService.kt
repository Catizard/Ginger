package com.github.catizard.ginger.song.service

import com.github.catizard.ginger.song.mapper.SongDataMapper
import com.github.catizard.ginger.song.model.MinimalSongDataDto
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

    fun selectMinimalList(): List<MinimalSongDataDto> {
        return mapper.selectMinimalList()
    }

    fun pageList(queryVo: QuerySongDataVo): PageResponse<List<SongData>> {
        val songs = mapper.selectList(queryVo)
        val count = mapper.selectCount(queryVo)
        return PageResponse(queryVo, count, songs)
    }

    /**
     * Query the songs by md5 list with chunked implementation
     */
    fun chunkQueryByMD5s(md5s: List<String>): List<SongData> {
        return md5s.chunked(500).flatMap {
            mapper.selectList(QuerySongDataVo(md5s = it))
        }
    }
}