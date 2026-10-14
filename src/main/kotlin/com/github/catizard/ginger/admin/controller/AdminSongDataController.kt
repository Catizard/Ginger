package com.github.catizard.ginger.admin.controller

import com.github.catizard.ginger.song.model.MinimalSongDataDto
import com.github.catizard.ginger.song.service.SongDataService
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController

@RestController
@RequestMapping("/api/v1/admin/song")
class AdminSongDataController(
    private val service: SongDataService
) {

    @GetMapping("/selectMinimalList")
    fun selectMinimalList(): ResponseEntity<List<MinimalSongDataDto>> {
        return ResponseEntity.ok(service.selectMinimalList())
    }
}