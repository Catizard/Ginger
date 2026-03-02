package com.github.catizard.ginger.files.service

import com.github.catizard.ginger.files.FileEntryDto
import com.github.catizard.ginger.files.HealthReportDto
import com.github.catizard.ginger.files.QueryFileEntryVo
import com.github.catizard.ginger.files.mapper.FileEntryMapper
import com.github.catizard.ginger.util.PageResponse
import org.springframework.stereotype.Service

@Service
class FilesService(val mapper: FileEntryMapper) {
    companion object {
        const val DOWNLOAD_URL_BASE = "https://pixeldrain.com/api/filesystem"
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

    fun health(): HealthReportDto {
        // 1) Get directories under BMS/
        // 2) Scan invidual directories
        // 3) Compare all files
        // 4) Generate the report
        TODO()
    }
}