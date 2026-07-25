package com.github.catizard.ginger.files.service

import com.github.catizard.ginger.files.HealthReportDto
import com.github.catizard.ginger.files.mapper.FileEntryMapper
import com.github.catizard.ginger.files.model.*
import com.github.catizard.ginger.song.mapper.SongDataMapper
import com.github.catizard.ginger.song.model.QuerySongDataVo
import com.github.catizard.ginger.song.model.SongData
import com.github.catizard.ginger.storage.service.StorageService
import com.github.catizard.ginger.util.OrderDirection
import com.github.catizard.ginger.util.PageResponse
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import org.springframework.web.util.UriUtils

@Service
class FilesService(
    val mapper: FileEntryMapper,
    val fileLogService: FileLogService,
    val storageService: StorageService,
    val songDataMapper: SongDataMapper,
) {
    companion object {
        // We use .net url as the default
        const val DOWNLOAD_URL_NET = "https://pixeldrain.net/api/filesystem"
        const val DOWNLOAD_URL_COM = "https://pixeldrain.com/api/filesystem"

        fun buildDownloadURL(directoryID: String, fileName: String, useCom: Boolean = false): String {
            val urlPrefix = if (useCom) DOWNLOAD_URL_COM else DOWNLOAD_URL_NET
            return "${urlPrefix}/$directoryID/${UriUtils.encodePathSegment(fileName, "UTF-8")}"
        }
    }

    fun selectList(queryVo: QueryFileEntryVo): PageResponse<List<FileEntryDto>> {
        val orderBy = FileEntryOrderColumns.valueOf(queryVo.orderBy)
        val orderDirection = OrderDirection.valueOf(queryVo.orderDirection)
        val fileEntries = mapper.selectList(queryVo, orderBy, orderDirection)
        if (fileEntries.isEmpty()) return PageResponse(queryVo, 0, listOf())
        val entryIDToSongCount = songDataMapper.selectList(QuerySongDataVo(entryIDs = fileEntries.map { it.id }))
            .groupingBy { it.entryID }
            .eachCount()
        val count = mapper.selectCount(queryVo)
        return PageResponse(queryVo, count, fileEntries.map {
            FileEntryDto(it, emptyList(), songCount = entryIDToSongCount[it.id] ?: 0)
        })
    }

    /**
     * Query one package by a sabun's md5. If one sabun is included in multiple packages, one of them will be returned.
     *  This can be viewed as an error, but at the server's view it's not necessary to forbid it explictly. Because in
     *  most cases this won't lead to a notable issue
     */
    fun queryPackage(md5: String, useCom: Boolean = false): FileEntryDto? {
        val fileEntries = mapper.selectList(QueryFileEntryVo(md5 = md5))
        if (fileEntries.isEmpty()) return null
        val entry = fileEntries.first()
        val songs = songDataMapper.selectList(QuerySongDataVo(entryID = entry.id))

        return FileEntryDto(entry, songs, useCom = useCom)
    }

    /**
     * Query multiple packages by multiple sabuns' md5. Similar to the single package query one, this function returns
     *  one of the multiple packages that share one sabun. However, this behavior won't cause it returns duplicated
     *  packages.
     *
     * @apiNote This function is forced to split queries into chunks.
     */
    fun queryPackage(md5s: List<String>): List<FileEntryDto>? {
        val fileEntries: List<FileEntry> = md5s.chunked(500).flatMap {
            mapper.selectList(QueryFileEntryVo(md5s = it))
        }

        if (fileEntries.isEmpty()) return null
        val songs = songDataMapper.selectList(
            QuerySongDataVo(
            entryIDs = fileEntries.map { it.id }
        ))
        return fileEntries.map { FileEntryDto(it, songs.filter { sd -> sd.entryID == it.id }) }
    }

    /**
     * Register a package. This will create an entry into table `file_entries`, which represents the package itself
     *  and one or more entries into table `song_data`, which are the sabuns.
     *
     * Please note this function wouldn't update the entries in difficult tables too. They are updated at daily jobs.
     */
    @Transactional
    fun registerPackage(candidate: RegisterPackageVo) {
        fileLogService.insertUploadLog(candidate.fileSize, candidate.fileName)
        val fileEntry = FileEntry(candidate)
        validateBeforeInsert(fileEntry)
        mapper.insert(fileEntry)
        val songs = candidate.models.map { SongData(fileEntry.id, it) }
        songDataMapper.insertBatch(songs)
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

    @Transactional
    fun delete(md5s: List<String>) {
        if (md5s.isEmpty()) return
        val entries = mapper.selectList(QueryFileEntryVo(md5s = md5s))

        if (entries.isEmpty()) {
            return
        }

        if (entries.size == 1) {
            fileLogService.insertDeleteLog(entries[0].fileSize, entries[0].fileName)
            mapper.delete(entries[0].id)
            songDataMapper.deleteByEntryID(entries[0].id)
            return
        }

        fileLogService.insertDeleteLogs(entries.map { entry -> Pair(entry.fileSize, entry.fileName) })
        val ids = entries.map { it.id }
        mapper.deleteBatch(ids)
        songDataMapper.deleteByEntryIDs(ids)
    }

    @Transactional
    fun delete(id: Int) {
        val entry = mapper.findByID(id) ?: return
        fileLogService.insertDeleteLog(fileSize = entry.fileSize, fileName = entry.fileName)
        mapper.delete(id)
        songDataMapper.deleteByEntryID(id)
    }

    /**
     * Delete a package and its actual storage
     */
    @Transactional
    fun fullDelete(id: Int) {
        val entry = mapper.findByID(id) ?: return
        storageService.fsRemove("${entry.shardMD5.substring(0, 2)}/${entry.fileName}")
        delete(id)
    }

    fun banPackage(param: BanPackageVo) {
        val entry = mapper.findByID(param.id) ?: return
        if (entry.banned != 0) {
            return
        }
        mapper.banPackage(param.id, param.bannedReason)
    }

    fun unbanPackage(id: Int) {
        val entry = mapper.findByID(id) ?: return
        if (entry.banned == 0) {
            return
        }
        mapper.unbanPackage(id)
    }

    private fun validateBeforeInsert(fileEntry: FileEntry) {
        if (fileEntry.fileName == "") throw IllegalArgumentException("File name cannot be empty")
        if (fileEntry.shardMD5 == "") throw IllegalArgumentException("Shard MD5 cannot be empty")
        if (fileEntry.directoryID == "") throw IllegalArgumentException("Directory ID cannot be empty")
    }
}