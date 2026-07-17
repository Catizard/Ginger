package com.github.catizard.ginger.table.controller

import com.github.catizard.ginger.table.model.QuerySpecialTableVo
import com.github.catizard.ginger.table.model.TableHeaderDto
import com.github.catizard.ginger.table.service.SpecialTableService
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController

/**
 * SpecialTable stores the table that should be shown at the frontpage for navigation. Like
 *  [Commonly Used Tables] and [Recent Events]
 */
@RestController
@RequestMapping("/api/v1/table/special")
class SpecialTableController(
    private val service: SpecialTableService
) {
    @PostMapping("/selectListWithFullInfo")
    fun selectList(@RequestBody query: QuerySpecialTableVo): List<TableHeaderDto> {
        return service.selectListWithFullInfo(query)
    }
}