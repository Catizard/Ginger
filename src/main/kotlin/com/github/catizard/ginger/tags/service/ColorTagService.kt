package com.github.catizard.ginger.tags.service

import com.github.catizard.ginger.table.mapper.TableHeaderMapper
import com.github.catizard.ginger.tags.ColorTag
import com.github.catizard.ginger.tags.InsertColorTagVo
import com.github.catizard.ginger.tags.QueryColorTagVo
import com.github.catizard.ginger.tags.UpdateColorTagVo
import com.github.catizard.ginger.tags.mapper.ColorTagMapper
import org.springframework.stereotype.Service

@Service
class ColorTagService(
    private val mapper: ColorTagMapper,
    private val headerMapper: TableHeaderMapper,
) {
    fun findByID(id: Int): ColorTag? {
        return mapper.findByID(id)
    }

    fun selectList(queryVo: QueryColorTagVo): List<ColorTag> {
        return mapper.selectList(queryVo)
    }

    fun update(updateParam: UpdateColorTagVo) {
        return mapper.update(updateParam)
    }

    fun insert(insertParam: InsertColorTagVo) {
        val tag = ColorTag(insertParam)
        return mapper.insert(tag)
    }

    fun delete(id: Int) {
        return mapper.delete(id)
    }

    /**
     * Bind a color tag to a difficult table
     *
     * @param headerID difficult table's header id
     * @param tagID the binding tag's id, could be -1, which represents unbind
     */
    fun bindTagToTable(headerID: Int, tagID: Int) {
        headerMapper.updateTag(headerID, tagID)
    }
}