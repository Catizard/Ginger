package com.github.catizard.ginger.files.service

import com.github.catizard.ginger.admin.OperatorContext
import com.github.catizard.ginger.event.model.PackageDeleteEvent
import com.github.catizard.ginger.files.mapper.FileEntryMapper
import com.github.catizard.ginger.files.model.*
import com.github.catizard.ginger.song.mapper.SongDataMapper
import com.github.catizard.ginger.song.model.QuerySongDataVo
import com.github.catizard.ginger.song.model.SongData
import com.github.catizard.ginger.song.service.SongDataService
import com.github.catizard.ginger.storage.service.StorageService
import com.github.catizard.ginger.util.OrderDirection
import com.github.catizard.ginger.util.PageResponse
import org.springframework.context.ApplicationEventPublisher
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional

@Service
class FilesService(
    private val mapper: FileEntryMapper,
    private val fileLogService: FileLogService,
    private val storageService: StorageService,
    private val songDataMapper: SongDataMapper,
    private val eventPublisher: ApplicationEventPublisher,
) {
    fun selectList(queryVo: QueryFileEntryVo): PageResponse<List<FileEntryDto>> {
        val orderBy = FileEntryOrderColumns.valueOf(queryVo.orderBy)
        val orderDirection = OrderDirection.valueOf(queryVo.orderDirection)
        val fileEntries = mapper.selectList(queryVo, orderBy, orderDirection)
        if (fileEntries.isEmpty()) return PageResponse(queryVo, 0, listOf())
        val songs = songDataMapper.selectList(QuerySongDataVo(entryIDs = fileEntries.map { it.id }))
        val entryIDToSongs = songs.groupBy { it.entryID }
        val count = mapper.selectCount(queryVo)
        return PageResponse(queryVo, count, fileEntries.map {
            buildFileEntryDto(it, entryIDToSongs[it.id] ?: emptyList(), queryVo.useDirectURL)
        })
    }

    /**
     * Query one package by a sabun's md5. If one sabun is included in multiple packages, one of them will be returned.
     *  This can be viewed as an error, but at the server's view it's not necessary to forbid it explictly. Because in
     *  most cases this won't lead to a notable issue
     */
    fun queryPackage(md5: String, useCom: Boolean = false, useDirectURL: Boolean = true): FileEntryDto? {
        val fileEntries = mapper.selectList(QueryFileEntryVo(md5 = md5))
        if (fileEntries.isEmpty()) return null
        val entry = fileEntries.first()
        val songs = songDataMapper.selectList(QuerySongDataVo(entryID = entry.id))
        mapper.updateAccessCount(entry.id)

        return buildFileEntryDto(entry, songs, useDirectURL)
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
        if (md5s.isEmpty()) return null
        val fileEntries: List<FileEntry> = md5s.chunked(500).flatMap {
            mapper.selectList(QueryFileEntryVo(md5s = it))
        }

        if (fileEntries.isEmpty()) return null
        val songs = songDataMapper.selectList( QuerySongDataVo(entryIDs = fileEntries.map { it.id }))
        return fileEntries.map {
            buildFileEntryDto(it, songs.filter { song -> song.entryID == it.id })
        }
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

            eventPublisher.publishEvent(PackageDeleteEvent(
                actor = OperatorContext.safeGet(),
                fileNames = entries.map { it.fileName }
            ))

            return
        }

        fileLogService.insertDeleteLogs(entries.map { entry -> Pair(entry.fileSize, entry.fileName) })
        val ids = entries.map { it.id }
        mapper.deleteBatch(ids)
        songDataMapper.deleteByEntryIDs(ids)

        eventPublisher.publishEvent(PackageDeleteEvent(
            actor = OperatorContext.safeGet(),
            fileNames = entries.map { it.fileName }
        ))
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
        storageService.delete("${entry.shardMD5.substring(0, 2)}/${entry.fileName}")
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

    fun updateImageFiles(updateVo: UpdateImageFilesVo) {
        mapper.updateImageFiles(updateVo)
    }

    private fun validateBeforeInsert(fileEntry: FileEntry) {
        if (fileEntry.fileName == "") throw IllegalArgumentException("File name cannot be empty")
        if (fileEntry.shardMD5 == "") throw IllegalArgumentException("Shard MD5 cannot be empty")
        if (fileEntry.directoryID == "") throw IllegalArgumentException("Directory ID cannot be empty")
    }

    private fun buildFileEntryDto(fileEntry: FileEntry, songs: List<SongData>, useDirectURL: Boolean = true): FileEntryDto {
        val downloadURL = storageService.buildDownloadURL(fileEntry.directoryID, fileEntry.fileName, useDirectURL)

        val bannerURL = if (fileEntry.bannerName != "") {
            storageService.buildImageURL(fileEntry.directoryID, fileEntry.publicID, fileEntry.bannerName)
        } else {
            ""
        }

        val backBMPURL = if (fileEntry.backBMPName != "") {
            storageService.buildImageURL(fileEntry.directoryID, fileEntry.publicID, fileEntry.backBMPName)
        } else {
            ""
        }

        val stageFileURL = if (fileEntry.stageFileName != "") {
            storageService.buildImageURL(fileEntry.directoryID, fileEntry.publicID, fileEntry.stageFileName)
        } else {
            ""
        }

        return FileEntryDto(
            fileEntry,
            songs = songs,
            downloadURL = downloadURL,
            bannerURL = bannerURL,
            backBMPURL = backBMPURL,
            stageFileURL = stageFileURL
        )
    }

    fun selectAll(): List<FileEntryDto> {
        val fileEntries = mapper.selectAll()
        val entryIDToSongs = songDataMapper.selectList(QuerySongDataVo()).groupBy { it.entryID }
        return fileEntries.map { buildFileEntryDto(it, entryIDToSongs[it.id] ?: emptyList()) }
    }

    fun minimalSelectAll(): List<MinimalFileEntryDto> {
        val fileEntries = mapper.minimalSelectAll()
        val entryIDToSongs = songDataMapper.selectMinimalList().groupBy { it.entryID }
        fileEntries.forEach { it.songs = entryIDToSongs[it.id] ?: emptyList() }
        return fileEntries
    }
}