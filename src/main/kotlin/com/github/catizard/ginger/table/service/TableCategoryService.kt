package com.github.catizard.ginger.table.service

import com.github.catizard.ginger.table.mapper.TableCategoryMapper
import com.github.catizard.ginger.table.model.TableCategory
import com.github.catizard.ginger.table.model.UpdateSortsVo
import org.springframework.stereotype.Service

@Service
class TableCategoryService(
    private val mapper: TableCategoryMapper,
) {
    fun insert(category: TableCategory) {
        mapper.insert(category)
    }

    fun updateSorts(params: List<UpdateSortsVo>) {
        return mapper.updateSorts(params)
    }

    fun selectList(): List<TableCategory> {
        return mapper.selectList()
    }
}