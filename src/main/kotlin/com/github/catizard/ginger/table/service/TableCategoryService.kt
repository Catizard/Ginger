package com.github.catizard.ginger.table.service

import com.github.catizard.ginger.table.mapper.TableCategoryMapper
import com.github.catizard.ginger.table.mapper.TableHeaderMapper
import com.github.catizard.ginger.table.model.InsertTableCategoryVo
import com.github.catizard.ginger.table.model.QueryTableCategoryVo
import com.github.catizard.ginger.table.model.TableCategory
import com.github.catizard.ginger.table.model.UpdateSortsVo
import com.github.catizard.ginger.table.model.UpdateTableCategoryVo
import org.springframework.stereotype.Service

@Service
class TableCategoryService(
    private val mapper: TableCategoryMapper,
    private val headerMapper: TableHeaderMapper
) {
    fun insert(category: InsertTableCategoryVo) {
        val category = TableCategory(category)
        mapper.insert(category)
    }

    fun insert(category: TableCategory) {
        mapper.insert(category)
    }

    fun findByID(id: Int): TableCategory? {
        return mapper.findByID(id)
    }

    fun update(param: UpdateTableCategoryVo) {
        mapper.update(param)
    }

    fun updateSorts(params: List<UpdateSortsVo>) {
        return mapper.updateSorts(params)
    }

    fun selectList(queryVo: QueryTableCategoryVo): List<TableCategory> {
        return mapper.selectList(queryVo)
    }

    fun bindCategoryToTable(headerID: Int, categoryID: Int) {
        return headerMapper.updateCategory(headerID, categoryID)
    }

    fun delete(id: Int) {
        return mapper.delete(id)
    }
}