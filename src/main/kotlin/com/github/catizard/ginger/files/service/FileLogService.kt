package com.github.catizard.ginger.files.service

import com.github.catizard.ginger.files.mapper.FileLogMapper
import com.github.catizard.ginger.files.model.FileLog
import com.github.catizard.ginger.files.model.QueryFileLogVo
import com.github.catizard.ginger.util.PageResponse
import org.springframework.stereotype.Service

@Service
class FileLogService(private val mapper: FileLogMapper) {
    fun selectList(queryVo: QueryFileLogVo): PageResponse<List<FileLog>> {
        val logs = mapper.selectList(queryVo)
        if (logs.isEmpty()) return PageResponse(queryVo, 0, listOf())
        val count = mapper.selectCount(queryVo)
        return PageResponse(queryVo, count, logs)
    }

    fun insertUploadLog(fileSize: Long, fileName: String) {
        mapper.insert(FileLog(type = "UPLOAD", fileSize = fileSize, fileName = fileName))
    }

    fun insertDeleteLog(fileSize: Long, fileName: String) {
        mapper.insert(FileLog(type = "DELETE", fileSize = fileSize, fileName = fileName))
    }

    fun insertDeleteLogs(files: List<Pair<Long, String>>) {
        mapper.insertBatch(files.map { file -> FileLog(type = "DELETE", fileSize = file.first, fileName = file.second)})
    }
}