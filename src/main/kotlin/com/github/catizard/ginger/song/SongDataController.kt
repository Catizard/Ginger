package com.github.catizard.ginger.song

import com.github.catizard.ginger.song.model.QuerySongDataVo
import com.github.catizard.ginger.song.model.SongData
import com.github.catizard.ginger.song.service.SongDataService
import com.github.catizard.ginger.util.MustBePaged
import com.github.catizard.ginger.util.PageResponse
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController

@RestController
@RequestMapping("/api/v1/song")
class SongDataController(
    private val service: SongDataService,
) {
    @GetMapping("/querySongsByEntryID/{id}")
    fun selectList(@PathVariable("id") id: Int): ResponseEntity<List<SongData>> {
        val songs = service.selectList(QuerySongDataVo(entryID = id))
        return ResponseEntity.ok(songs)
    }

    @MustBePaged
    @PostMapping("/selectList")
    fun selectList(@RequestBody query: QuerySongDataVo): ResponseEntity<PageResponse<List<SongData>>> {
        val response = service.pageList(query)
        return ResponseEntity.ok(response)
    }
}