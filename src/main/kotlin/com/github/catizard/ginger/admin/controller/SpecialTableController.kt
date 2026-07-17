package com.github.catizard.ginger.admin.controller

import com.github.catizard.ginger.table.model.SpecialTable
import com.github.catizard.ginger.table.service.SpecialTableService
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController

@RestController
@RequestMapping("/api/v1/admin/table/special")
class AdminSpecialTableController(
    private val service: SpecialTableService
) {
    @PostMapping("/insert")
    fun insert(@RequestBody insertParam: SpecialTable): ResponseEntity<Unit> {
        service.insert(insertParam)
        return ResponseEntity.ok().build()
    }

    @GetMapping("/delete/{id}")
    fun delete(@PathVariable("id") id: Int): ResponseEntity<Unit> {
        service.delete(id)
        return ResponseEntity.ok().build()
    }
}