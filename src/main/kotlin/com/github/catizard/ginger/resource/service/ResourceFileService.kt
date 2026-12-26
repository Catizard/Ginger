package com.github.catizard.ginger.resource.service

import com.github.catizard.ginger.resource.mapper.ResourceFileMapper
import com.github.catizard.ginger.resource.model.QueryResourceFileVo
import com.github.catizard.ginger.resource.model.ResourceFile
import com.github.catizard.ginger.util.PageResponse
import org.springframework.stereotype.Service

@Service
class ResourceFileService(
    private val mapper: ResourceFileMapper
) {
    fun pageList(queryVo: QueryResourceFileVo): PageResponse<List<ResourceFile>> {
        val count = mapper.selectCount(queryVo)
        val fileList = mapper.selectList(queryVo)
        return PageResponse(queryVo, count, fileList)
    }

    fun selectList(queryVo: QueryResourceFileVo): List<ResourceFile> {
        return mapper.selectList(queryVo)
    }

    fun findByID(id: Int): ResourceFile? {
        return mapper.findByID(id)
    }

    fun insert(resourceFile: ResourceFile): Int {
        mapper.insert(resourceFile)
        return resourceFile.id
    }

    fun update(resourceFile: ResourceFile) {
        mapper.update(resourceFile)
    }

    fun delete(id: Int) {
        mapper.delete(id)
    }
}
