package com.github.catizard.ginger.admin.controller

import com.github.catizard.ginger.dict.InsertDictDataVo
import com.github.catizard.ginger.dict.InsertDictTypeVo
import com.github.catizard.ginger.dict.service.DictService
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController

@RestController
@RequestMapping("/api/v1/admin/dict")
class AdminDictController(
    private val service: DictService,
) {
    @PostMapping("/type/insert")
    fun insertDictType(@RequestBody insertParam: InsertDictTypeVo): ResponseEntity<Unit> {
        service.insertDictType(insertParam)
        return ResponseEntity.ok().build()
    }

    @PostMapping("/data/insert")
    fun insertDictData(@RequestBody insertParam: InsertDictDataVo): ResponseEntity<Unit> {
        service.insertDictData(insertParam)
        return ResponseEntity.ok().build()
    }

    @GetMapping("/type/delete/{id}")
    fun deleteDictType(@PathVariable("id") id: Int): ResponseEntity<Unit> {
        service.deleteDictType(id)
        return ResponseEntity.ok().build()
    }

    @GetMapping("/data/delete/{id}")
    fun deleteDictData(@PathVariable("id") id: Int): ResponseEntity<Unit> {
        service.deleteDictData(id)
        return ResponseEntity.ok().build()
    }
}