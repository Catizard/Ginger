package com.github.catizard.ginger.files.service

import com.github.catizard.ginger.files.mapper.FileEntryMapper
import com.github.catizard.ginger.files.mapper.FilePendingMapper
import com.github.catizard.ginger.files.model.DiffSongType
import com.github.catizard.ginger.files.model.DiffSongVo
import com.github.catizard.ginger.files.model.FileEntryDto
import com.github.catizard.ginger.files.model.FileEntryOrderColumns
import com.github.catizard.ginger.files.model.FilePending
import com.github.catizard.ginger.files.model.FilePendingStatus
import com.github.catizard.ginger.files.model.FilePendingType
import com.github.catizard.ginger.files.model.InsertFilePendingVo
import com.github.catizard.ginger.files.model.QueryFileEntryVo
import com.github.catizard.ginger.files.model.QueryFilePendingVo
import com.github.catizard.ginger.files.model.RegisterCheckDto
import com.github.catizard.ginger.files.model.RegisterCheckStatus
import com.github.catizard.ginger.files.model.RegisterCheckVo
import com.github.catizard.ginger.files.model.RegisterConfirmVo
import com.github.catizard.ginger.files.model.RegisterInitializeDto
import com.github.catizard.ginger.files.model.RegisterModelVo
import com.github.catizard.ginger.files.model.RegisterPackageVo
import com.github.catizard.ginger.song.mapper.SongDataMapper
import com.github.catizard.ginger.song.model.QuerySongDataVo
import com.github.catizard.ginger.song.model.UpdateSongDataVo
import com.github.catizard.ginger.storage.service.StorageService
import com.github.catizard.ginger.util.OrderDirection
import com.github.catizard.ginger.util.PageResponse
import io.github.oshai.kotlinlogging.KotlinLogging
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import tools.jackson.databind.ObjectMapper
import tools.jackson.module.kotlin.readValue
import java.util.UUID

/**
 * A pending queue of registering packages
 */
@Service
class FilePendingService(
    private val mapper: FilePendingMapper,
    private val filesService: FilesService,
    private val fileEntryMapper: FileEntryMapper,
    private val songDataMapper: SongDataMapper,
    private val objectMapper: ObjectMapper,
    private val storageService: StorageService
) {
    companion object {
        private val logger = KotlinLogging.logger {  }
    }

    fun insert(insertVo: InsertFilePendingVo): Int {
        val entity = insertVo.toEntity(objectMapper)
        mapper.insert(entity)
        return entity.id
    }

    fun selectList(queryVo: QueryFilePendingVo): List<FilePending> {
        return mapper.selectList(queryVo)
    }

    fun pageList(queryVo: QueryFilePendingVo): PageResponse<List<FilePending>> {
        val filePendings = mapper.selectList(queryVo)
        if (filePendings.isEmpty()) return PageResponse(queryVo, 0, listOf<FilePending>())
        val count = mapper.selectCount(queryVo)
        return PageResponse(queryVo, count, filePendings)
    }

    /**
     * registerCheck goes through the candidate packages passed in, identify their status
     *
     * @param candidates an array of candidate packages, ready to be uploaded
     * @return an array of each package's status
     */
    fun check(candidates: List<RegisterCheckVo>): List<RegisterCheckDto> {
        val mentionedMD5s = candidates.flatMap { query -> query.models.map { it.md5 } }.distinct()
        val inHandPackages = filesService.queryPackage(mentionedMD5s) ?: emptyList()

        // For each candidate, we try to find a corresponding package attach to it. It's possible
        //  that a single candidate is corresponding to multiple entries, but it's tolerable.
        // TODO: introduce more strict guard in the future
        return candidates.map { candidate ->
            val matchingMD5s = candidate.models.map { it.md5 }.toSet()
            val related = inHandPackages.find { fileEntry ->
                fileEntry.songs.any { song -> matchingMD5s.contains(song.md5) }
            }
            RegisterCheckDto(
                id = candidate.id,
                publicID = related?.publicID ?: "",
                shardMD5 = related?.shardMD5 ?: "",
                status = precheckBeforeRegisteration(candidate.models, related),
                fileName = related?.fileName ?: "",
                md5s = related?.songs?.map { it.md5 } ?: emptyList()
            )
        }
    }

    /**
     * Star the process of uploading a package
     */
    @Transactional
    fun initialize(candidate: RegisterPackageVo): RegisterInitializeDto {
        val md5s = candidate.models.map { it.md5 }
        val fileEntries = filesService.queryPackage(md5s) ?: emptyList()

        if (fileEntries.size > 1) {
            val collisionIDs = fileEntries.map { it.id }.joinToString()
            throw IllegalArgumentException("Multiple files matched with requested package: $collisionIDs")
        }

        val insertVo = if (fileEntries.isEmpty()) {
            val publicID = UUID.randomUUID().toString().substring(0, 8)
            InsertFilePendingVo.newFullyNewPackageRequest(candidate, publicID)
        } else {
            val fileEntry = fileEntries[0]
            val status = precheckBeforeRegisteration(candidate.models, fileEntry)
            if (status != RegisterCheckStatus.FULLY_MISSING && status != RegisterCheckStatus.SUPERSET) {
                throw IllegalArgumentException("Package status: $status is not permitted to be uploaded")
            }
            InsertFilePendingVo.newMixedPackageRequest(candidate, fileEntry)
        }

        val id = insert(insertVo)
        return RegisterInitializeDto(id, insertVo.publicID)
    }

    /**
     * Confirm a upload request and commit the changes to the server
     *
     * WARNING: This function is locked on a single row
     */
    @Transactional
    fun confirm(confirmVo: RegisterConfirmVo) {
        mapper.lockRow(confirmVo.id)
        val request = mapper.findByID(confirmVo.id) ?: throw IllegalArgumentException("Request ${confirmVo.id} doens't exist")

        val requestStatus = FilePendingStatus.valueOf(request.status )
        if (requestStatus != FilePendingStatus.AWAIT) {
            logger.error { "Caught a request trying to cofirm a pending request that's not awaiting a result" }
            return
        }

        val requestType = FilePendingType.valueOf(request.type)
        val diffSongs = objectMapper.readValue<List<DiffSongVo>>(request.diffSong)
        if (requestType == FilePendingType.FULLY_NEW) {
            val insertEntity = request.toFileEntryEntity(confirmVo.directoryID, confirmVo.fileSize)
            fileEntryMapper.insert(insertEntity)
            val songs = diffSongs.map { it.songData }.onEach { song -> song.entryID = insertEntity.id }
            songDataMapper.insertBatch(songs)
        } else {
            val previousEntry = mapper.findByID(request.entryID!!)!!
            storageService.delete("${previousEntry.shardMD5.substring(0, 2)}/${previousEntry.fileName}")
            val updateVo = request.toUpdateFileEntry(confirmVo.directoryID, confirmVo.fileSize)
            fileEntryMapper.update(updateVo)
            val insertSongs = diffSongs.filter { it.type == DiffSongType.INSERT }
            if (insertSongs.isNotEmpty()) {
                songDataMapper.insertBatch(diffSongs.filter { it.type == DiffSongType.INSERT }.map { it.songData })
            }
            // TODO: I may need a updateBatch instead
            diffSongs.filter { it.type == DiffSongType.UPDATE }.forEach { songDataMapper.update(UpdateSongDataVo(it.songData))}
        }

        mapper.markDone(request.id)
    }

    @Transactional
    fun cancel(id: Int) {
        mapper.lockRow(id)
        val request = mapper.findByID(id) ?: throw IllegalArgumentException("Request $id doens't exist")

        val requestStatus = FilePendingStatus.valueOf(request.status)
        if (requestStatus != FilePendingStatus.AWAIT) {
            logger.error { "Caught a request trying to cancel a pending request that's not awaiting a result" }
            return
        }

        mapper.markCancel(id)
    }

    /**
     * Precheck the uploading package's status before actually uploading it
     *
     * @param models the uploading package's charts
     * @param fileEntry the corresponding file entry on the server, null means server can't find one
     * @return a status value indicates the uploading package
     */
    private fun precheckBeforeRegisteration(
        models: List<RegisterModelVo>,
        fileEntry: FileEntryDto?
    ): RegisterCheckStatus {
        val md5sInHand = fileEntry?.songs?.map { it.md5 }?.toSet() ?: emptySet()
        val candidateMD5s = models.map { it.md5 }.toSet()

        if (md5sInHand.containsAll(candidateMD5s)) {
            return RegisterCheckStatus.FULLY_COMPLETE
        }

        // There's a reason to make FULLY_COMPLETE's priority > SELF_CONFLICT: to make the client
        //  delete the duplicated packages quicker
        if (checkSelfConflict(models)) {
            return RegisterCheckStatus.SELF_CONFLICT
        }

        if (fileEntry == null) {
            return RegisterCheckStatus.FULLY_MISSING
        }

        if (candidateMD5s.containsAll(md5sInHand)) {
            return RegisterCheckStatus.SUPERSET
        }

        return RegisterCheckStatus.CONFLICT
    }

    private fun checkSelfConflict(models: List<RegisterModelVo>): Boolean {
        val md5s = models.map { it.md5 }.toSet()
        return md5s.size != models.size
    }
}