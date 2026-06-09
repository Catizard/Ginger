package com.github.catizard.ginger.files.service

import com.github.catizard.ginger.files.FileEntry
import com.github.catizard.ginger.files.FileEntryDto
import com.github.catizard.ginger.files.HealthReportDto
import com.github.catizard.ginger.files.QueryFileEntryVo
import com.github.catizard.ginger.files.RegisterPackageVo
import com.github.catizard.ginger.files.mapper.FileEntryMapper
import com.github.catizard.ginger.storage.service.StorageService
import com.github.catizard.ginger.util.PageResponse
import org.springframework.stereotype.Service
import org.springframework.web.util.UriUtils

@Service
class FilesService(val storageService: StorageService, val mapper: FileEntryMapper) {
    companion object {
        const val DOWNLOAD_URL_BASE = "https://pixeldrain.com/api/filesystem"

        fun buildDownloadURL(directoryID: String, fileName: String): String {
            return "${DOWNLOAD_URL_BASE}/$directoryID/${UriUtils.encodePathSegment(fileName, "UTF-8")}"
        }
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

    fun queryPackage(md5s: List<String>): List<FileEntryDto>? {
        val fileEntries: List<FileEntry> = md5s.chunked(50).flatMap {
            mapper.selectList(QueryFileEntryVo(md5s = it))
        }

        if (fileEntries.isEmpty()) return null
        // NOTE: One md5 can be included in multiple entries, this can be viewed as an error,
        //  but in the other perspective we didn't put any restriction on it. The clients,
        //  should handle this situation by themselves
        return fileEntries.map { FileEntryDto(it, DOWNLOAD_URL_BASE) }
    }

    fun registerPackage(candidate: RegisterPackageVo) {
        val fileEntry = FileEntry(candidate)
        validateBeforeInsert(fileEntry)
        mapper.insert(fileEntry)
    }

    fun health(): HealthReportDto {
        // 1) Get directories under BMS/
        val rootNode = storageService.fsGetRoot()
        // 2) Scan invidual directories
        val problems = rootNode.children.map { child ->
            val inStorageButNotDatabase = mutableListOf<String>()
            val inDatabaseButNotStorage = mutableListOf<String>()
            if (child.type == "dir") {
                val childNode = storageService.fsGetNode(child.path)
                val packages = mapper.selectList(QueryFileEntryVo(directoryID = child.id))
                // 3) Compare all files
                val want = packages.map { it.fileName }.toSet()
                val inHand = childNode.children.filter { it.name != ".search_index.gz" }.map { it.name }.toSet()
                for (name in inHand) {
                    if (!want.contains(name)) {
                        inDatabaseButNotStorage.add(name)
                    }
                }
                for (name in want) {
                    if (!inHand.contains(name)) {
                        inStorageButNotDatabase.add(name)
                    }
                }
            }
            return@map Pair(inStorageButNotDatabase, inDatabaseButNotStorage)
        }.toList()
        val inStorageButNotDatabase = problems.flatMap { it.first }
        val inDatabaseButNotStorage = problems.flatMap { it.second }
        // 4) Generate the report
        return HealthReportDto(inStorageButNotDatabase, inDatabaseButNotStorage)
    }

    fun delete(md5s: List<String>) {
        if (md5s.isEmpty()) return
        return mapper.delete(md5s)
    }

    private fun validateBeforeInsert(fileEntry: FileEntry) {
        if (fileEntry.fileName == "") throw IllegalArgumentException("File name cannot be empty")
        if (fileEntry.shardMD5 == "") throw IllegalArgumentException("Shard MD5 cannot be empty")
        if (fileEntry.directoryID == "") throw IllegalArgumentException("Directory ID cannot be empty")
        if (fileEntry.md5s == "") throw IllegalArgumentException("MD5s cannot be empty")
    }
}