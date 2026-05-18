package com.github.catizard.ginger.table.controller

import com.github.catizard.ginger.table.model.TableCategory
import com.github.catizard.ginger.table.model.UpdateSortsVo
import com.github.catizard.ginger.table.service.TableCategoryService
import com.github.catizard.ginger.util.RequiresAdminToken
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController

@RestController
@RequestMapping("/api/v1/table/category")
class TableCategoryController(
    private val service: TableCategoryService
) {
    @RequiresAdminToken
    @PostMapping("/insert")
    fun insert(@RequestBody category: TableCategory): ResponseEntity<Unit> {
        service.insert(category)
        return ResponseEntity.ok().build()
    }

    @RequiresAdminToken
    @PostMapping("/update/sorts")
    fun updateSorts(@RequestBody params: List<UpdateSortsVo>): ResponseEntity<Unit> {
        service.updateSorts(params)
        return ResponseEntity.ok().build()
    }

    @GetMapping("/selectList")
    fun selectList(): ResponseEntity<List<TableCategory>> {
        val categories = service.selectList()
        return ResponseEntity.ok(categories)
    }
}