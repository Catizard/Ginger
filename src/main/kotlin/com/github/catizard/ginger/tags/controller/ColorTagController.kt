package com.github.catizard.ginger.tags.controller

import com.github.catizard.ginger.tags.ColorTag
import com.github.catizard.ginger.tags.QueryColorTagVo
import com.github.catizard.ginger.tags.service.ColorTagService
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController

@RestController
@RequestMapping("/api/v1/tags")
class ColorTagController(
    private val service: ColorTagService
) {
    @PostMapping("/selectList")
    fun selectList(queryVo: QueryColorTagVo): ResponseEntity<List<ColorTag>> {
        val tags = service.selectList(queryVo)
        return ResponseEntity.ok(tags)
    }

    @GetMapping("/findByID/{id}")
    fun findByID(@PathVariable("id") id: Int): ResponseEntity<ColorTag> {
        val tag = service.findByID(id) ?: return ResponseEntity.notFound().build()
        return ResponseEntity.ok(tag)
    }
}