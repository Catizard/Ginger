package com.github.catizard.ginger.download.service

import com.github.catizard.ginger.download.FileEntryDto
import com.github.catizard.ginger.download.mapper.FileEntryMapper
import org.springframework.stereotype.Service

@Service
class DownloadService(val mapper: FileEntryMapper) {
    companion object {
        const val DOWNLOAD_URL_BASE = "https://pixeldrain.com/d/"
    }

    fun queryPackage(md5: String): FileEntryDto? {
        val fileEntries = mapper.select(md5)
        if (fileEntries.isEmpty()) return null
        return FileEntryDto(fileEntries[0], DOWNLOAD_URL_BASE)
    }
}