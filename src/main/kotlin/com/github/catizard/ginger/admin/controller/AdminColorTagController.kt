package com.github.catizard.ginger.admin.controller

import com.github.catizard.ginger.tags.BindTagToTableVo
import com.github.catizard.ginger.tags.InsertColorTagVo
import com.github.catizard.ginger.tags.UpdateColorTagVo
import com.github.catizard.ginger.tags.service.ColorTagService
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.*

@RestController
@RequestMapping("/api/v1/admin/tags")
class AdminColorTagController(
    private val service: ColorTagService
) {
    /**
     * Bind a color tag to a difficult table
     */
    @PostMapping("/bind/table")
    fun bindToTable(@RequestBody param: BindTagToTableVo): ResponseEntity<Unit> {
        service.bindTagToTable(headerID = param.headerID, tagID = param.tagID)
        return ResponseEntity.ok().build()
    }

    @PostMapping("/insert")
    fun insert(@RequestBody insertParam: InsertColorTagVo): ResponseEntity<Unit> {
        service.insert(insertParam)
        return ResponseEntity.ok().build()
    }

    @PostMapping("/update")
    fun update(@RequestBody updateParam: UpdateColorTagVo): ResponseEntity<Unit> {
        service.update(updateParam)
        return ResponseEntity.ok().build()
    }

    @GetMapping("/delete/{id}")
    fun delete(@PathVariable("id") id: Int): ResponseEntity<Unit> {
        service.delete(id)
        return ResponseEntity.ok().build()
    }
}