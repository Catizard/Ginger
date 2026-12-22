package com.github.catizard.ginger.resource.service

import com.github.catizard.ginger.files.model.*
import com.github.catizard.ginger.resource.mapper.ResourceFileMapper
import com.github.catizard.ginger.resource.model.QueryResourceFileVo
import com.github.catizard.ginger.resource.model.ResourceFile
import com.github.catizard.ginger.resource.model.UploadFileInfoVo
import com.github.catizard.ginger.util.PageResponse
import org.springframework.stereotype.Service

@Service
class ResourceFileService(
    private val mapper: ResourceFileMapper
) {
    fun selectList(queryVo: QueryResourceFileVo): PageResponse<List<ResourceFile>> {
        TODO()
    }

    fun initialize(uploadFileInfoVo: UploadFileInfoVo): RegisterInitializeDto {
        TODO()
    }

    fun confirm(registerConfirmVo: RegisterConfirmVo) {
        TODO()
    }

    fun cancel(id: Int) {
        TODO()
    }
}