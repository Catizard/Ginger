package com.github.catizard.ginger.dict.controller

import com.github.catizard.ginger.dict.DictData
import com.github.catizard.ginger.dict.DictType
import com.github.catizard.ginger.dict.QueryDictDataVo
import com.github.catizard.ginger.dict.QueryDictTypeVo
import com.github.catizard.ginger.dict.service.DictService
import com.github.catizard.ginger.util.MustBePaged
import com.github.catizard.ginger.util.PageResponse
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController

@RestController
@RequestMapping("/api/v1/dict")
class DictController(
    private val service: DictService
) {
    @MustBePaged
    @PostMapping("/type/selectList")
    fun selectTypeList(@RequestBody queryVo: QueryDictTypeVo): ResponseEntity<PageResponse<List<DictType>>> {
        return ResponseEntity.ok(service.selectTypeList(queryVo))
    }

    @MustBePaged
    @PostMapping("/data/selectList")
    fun selectDataList(@RequestBody queryVo: QueryDictDataVo): ResponseEntity<PageResponse<List<DictData>>> {
        return ResponseEntity.ok(service.selectDataList(queryVo))
    }
}