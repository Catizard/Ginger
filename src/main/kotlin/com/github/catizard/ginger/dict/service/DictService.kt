package com.github.catizard.ginger.dict.service

import com.github.catizard.ginger.dict.DictData
import com.github.catizard.ginger.dict.DictType
import com.github.catizard.ginger.dict.InsertDictDataVo
import com.github.catizard.ginger.dict.InsertDictTypeVo
import com.github.catizard.ginger.dict.QueryDictDataVo
import com.github.catizard.ginger.dict.QueryDictTypeVo
import com.github.catizard.ginger.dict.mapper.DictDataMapper
import com.github.catizard.ginger.dict.mapper.DictTypeMapper
import com.github.catizard.ginger.util.PageResponse
import org.springframework.stereotype.Service

@Service
class DictService(
    private val dictTypeMapper: DictTypeMapper,
    private val dictDataMapper: DictDataMapper
) {
    fun pageTypeList(queryVo: QueryDictTypeVo): PageResponse<List<DictType>> {
        val count = dictTypeMapper.selectCount(queryVo)
        val types = dictTypeMapper.selectList(queryVo)
        return PageResponse(queryVo, count, types)
    }

    fun selectTypeList(queryVo: QueryDictTypeVo): List<DictType> {
        return dictTypeMapper.selectList(queryVo)
    }

    fun pageDataList(queryVo: QueryDictDataVo): PageResponse<List<DictData>> {
        val count = dictDataMapper.selectCount(queryVo)
        val data = dictDataMapper.selectList(queryVo)
        return PageResponse(queryVo, count, data)
    }

    fun selectDataList(queryVo: QueryDictDataVo): List<DictData> {
        return dictDataMapper.selectList(queryVo)
    }

    fun insertDictType(insertParam: InsertDictTypeVo) {
        dictTypeMapper.insert(DictType(insertParam))
    }

    fun insertDictData(insertParam: InsertDictDataVo) {
        dictDataMapper.insert(DictData(insertParam))
    }

    fun deleteDictType(id: Int) {
        dictTypeMapper.delete(id)
    }

    fun deleteDictData(id: Int) {
        dictDataMapper.delete(id)
    }
}