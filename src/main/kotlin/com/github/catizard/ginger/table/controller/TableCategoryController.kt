package com.github.catizard.ginger.table.controller

import com.github.catizard.ginger.table.model.QueryTableCategoryVo
import com.github.catizard.ginger.table.model.TableCategory
import com.github.catizard.ginger.table.service.TableCategoryService
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController

@RestController
@RequestMapping("/api/v1/table/category")
class TableCategoryController(
    private val service: TableCategoryService
) {
    @PostMapping("/selectList")
    fun selectList(@RequestBody queryVo: QueryTableCategoryVo): ResponseEntity<List<TableCategory>> {
        val categories = service.selectList(queryVo)
        return ResponseEntity.ok(categories)
    }

    @GetMapping("/findByID/{id}")
    fun findByID(@PathVariable("id") id: Int): ResponseEntity<TableCategory> {
        val category = service.findByID(id) ?: return ResponseEntity.notFound().build()
        return ResponseEntity.ok(category)
    }
}