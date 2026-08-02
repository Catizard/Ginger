package com.github.catizard.ginger.files.service

import com.github.catizard.ginger.files.mapper.FileEntryMapper
import com.github.catizard.ginger.files.model.*
import com.github.catizard.ginger.song.mapper.SongDataMapper
import com.github.catizard.ginger.song.model.QuerySongDataVo
import com.github.catizard.ginger.song.model.SongData
import com.github.catizard.ginger.song.service.SongDataService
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
    private val songDataService: SongDataService,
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
        mapper.updateAccessCount(entry.id)

        return FileEntryDto(entry, songs, useCom = useCom)
    }

    /**
     * Query multiple packages by multiple sabuns' md5. Similar to the single package query one, this function returns
     *  one of the multiple packages that share one sabun. However, this behavior won't cause it returns duplicated
     *  packages.
     *
     * NOTE: This endpoint is only for internal usage so it doesn't update the access count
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

    /**
     * registerCheck goes through the candidate packages passed in, identify their status
     *
     * @param queryVo an array of candidate packages, ready to be uploaded
     * @return an array of each package's status
     */
    fun registerCheck(queryVo: List<RegisterCheckVo>): List<RegisterCheckDto> {
        val mentionedMD5s = queryVo.flatMap { query -> query.models.map { it.md5 } }.distinct()
        val songs = songDataService.chunkQueryByMD5s(mentionedMD5s)
        val entryIDToSongs = songs.groupBy { it.entryID }
        val md5ToEntryID = songs.associate { Pair(it.md5, it.entryID) }

        val entryIDs = songs.map { it.entryID }
        val idToFileEntry = if (songs.isEmpty()) {
            emptyMap()
        } else {
            mapper.selectList(QueryFileEntryVo(ids = entryIDs))
                .associateBy { it.id }
        }

        return queryVo.map { pkg ->
            val candidateMD5s = pkg.models.map { it.md5 }.toSet()
            if (candidateMD5s.size != pkg.models.size) {
                return@map RegisterCheckDto(pkg.id, RegisterCheckStatus.SELF_CONFLICT)
            }

            // Try finding a file entry by md5
            val any = pkg.models.find { md5ToEntryID.containsKey(it.md5) }
            if (any == null) {
                return@map RegisterCheckDto(pkg.id, RegisterCheckStatus.FULLY_MISSING)
            }

            val fileEntry = idToFileEntry[md5ToEntryID[any.md5]]
                ?: return@map RegisterCheckDto(pkg.id, RegisterCheckStatus.CONFLICT)
            val md5sInHand = entryIDToSongs[fileEntry.id]!!.map { it.md5 }.toSet()

            if (md5sInHand.containsAll(candidateMD5s)) {
                return@map RegisterCheckDto(pkg.id, RegisterCheckStatus.FULLY_COMPLETE)
            }

            if (candidateMD5s.containsAll(md5sInHand)) {
                return@map RegisterCheckDto(pkg.id, RegisterCheckStatus.SUPERSET, fileEntry.fileName)
            }

            return@map RegisterCheckDto(pkg.id, RegisterCheckStatus.CONFLICT, fileEntry.fileName)
        }
    }

    fun registerInitialize(queryVo: RegisterPackageVo) {
            TODO("Not yet implemented")
    }
}