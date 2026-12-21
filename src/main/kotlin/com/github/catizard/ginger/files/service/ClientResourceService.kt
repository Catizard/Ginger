package com.github.catizard.ginger.files.service

import com.github.catizard.ginger.files.mapper.ClientResourceMapper
import com.github.catizard.ginger.files.model.ClientResource
import com.github.catizard.ginger.files.model.QueryClientResourceVo
import com.github.catizard.ginger.util.PageResponse
import org.springframework.stereotype.Service

@Service
class ClientResourceService(
    private val mapper: ClientResourceMapper
) {
    fun selectList(queryVo: QueryClientResourceVo): PageResponse<List<ClientResource>> {
        TODO()
    }
}