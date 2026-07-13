package com.github.catizard.ginger.admin.controller

import com.github.catizard.ginger.table.model.BindCategoryToTableVo
import com.github.catizard.ginger.table.model.InsertTableCategoryVo
import com.github.catizard.ginger.table.model.TableCategory
import com.github.catizard.ginger.table.model.UpdateSortsVo
import com.github.catizard.ginger.table.model.UpdateTableCategoryVo
import com.github.catizard.ginger.table.service.TableCategoryService
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController

@RestController
@RequestMapping("/api/v1/admin/table/category")
class AdminTableCategoryController(
    private val service: TableCategoryService,
) {
    @PostMapping("/insert")
    fun insert(@RequestBody param: InsertTableCategoryVo): ResponseEntity<Unit> {
        service.insert(param)
        return ResponseEntity.ok().build()
    }

    @PostMapping("/update")
    fun update(@RequestBody param: UpdateTableCategoryVo): ResponseEntity<Unit> {
        service.update(param)
        return ResponseEntity.ok().build()
    }

    @PostMapping("/update/sorts")
    fun updateSorts(@RequestBody params: List<UpdateSortsVo>): ResponseEntity<Unit> {
        service.updateSorts(params)
        return ResponseEntity.ok().build()
    }

    /**
     * Bind a category to a difficult table
     */
    @PostMapping("/bind/table")
    fun bindToTable(@RequestBody param: BindCategoryToTableVo): ResponseEntity<Unit> {
        service.bindCategoryToTable(headerID = param.headerID, categoryID = param.categoryID)
        return ResponseEntity.ok().build()
    }

    @GetMapping("/delete/{id}")
    fun delete(@PathVariable("id") id: Int): ResponseEntity<Unit> {
        service.delete(id)
        return ResponseEntity.ok().build()
    }
}