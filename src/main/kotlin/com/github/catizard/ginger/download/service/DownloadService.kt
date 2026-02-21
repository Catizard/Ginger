package com.github.catizard.ginger.download.service

import com.github.catizard.ginger.download.FileEntryDto
import com.github.catizard.ginger.download.QueryFileEntryVo
import com.github.catizard.ginger.download.mapper.FileEntryMapper
import com.github.catizard.ginger.util.PageResponse
import org.springframework.stereotype.Service

@Service
class DownloadService(val mapper: FileEntryMapper) {
    companion object {
        const val DOWNLOAD_URL_BASE = "https://pixeldrain.com/api/filesystem/"
    }

    fun selectList(queryVo: QueryFileEntryVo): PageResponse<List<FileEntryDto>> {
        val fileEntries = mapper.selectList(queryVo)
        if (fileEntries.isEmpty()) return PageResponse(queryVo, 0, listOf())
        val count = mapper.selectCount(queryVo)
        return PageResponse(queryVo, count, fileEntries.map { FileEntryDto(it, DOWNLOAD_URL_BASE)})
    }

    fun queryPackage(md5: String): FileEntryDto? {
        val fileEntries = mapper.selectList(QueryFileEntryVo(md5 = md5))
        if (fileEntries.isEmpty()) return null
        return FileEntryDto(fileEntries[0], DOWNLOAD_URL_BASE)
    }
}