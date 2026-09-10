package com.github.catizard.ginger.files.service

import com.github.catizard.ginger.files.mapper.FileEntryMapper
import com.github.catizard.ginger.files.mapper.FileMismatchMapper
import com.github.catizard.ginger.files.model.*
import com.github.catizard.ginger.storage.service.StorageService
import com.github.catizard.ginger.util.PageResponse
import io.github.oshai.kotlinlogging.KotlinLogging
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional

@Service
class FileMismatchService(
    val mapper: FileMismatchMapper,
    val storageService: StorageService,
    val fileEntryMapper: FileEntryMapper,
) {
    companion object {
        val logger = KotlinLogging.logger {  }
    }

    /**
     * Audit the files from storage and in database, saving the result into the database
     */
    @Transactional
    fun auditFiles() {
        val inserts = compareFiles()
        if (inserts.isEmpty()) {
            return
        }
        mapper.deleteAll()
        val entities = inserts.map { FileMismatch(it) }
        mapper.insertBatch(entities)
    }

    fun selectList(queryVo: QueryFileMismatchVo): PageResponse<List<FileMismatch>> {
        val files = mapper.selectList(queryVo)
        val count = mapper.selectCount(queryVo)
        return PageResponse(queryVo, count, files)
    }

    /**
     * Compare the files from storage and in database. There're two possible mismatch cases:
     *
     * - The file is stored on storage service, but not indexed on server
     * - Server claims having the file, but storage service doesn't think so
     *
     * @return audit result, the mismatched files
     */
    private fun compareFiles(): List<InsertFileMismatchVo> {
        val rootNode = storageService.getRoot()

        return rootNode.children.flatMap { child ->
            if (child.type != "dir") {
                return@flatMap listOf()
            }

            val childNode = storageService.stat(child.name)
            val packages = fileEntryMapper.selectList(QueryFileEntryVo(directoryID = child.id))

            val remoteFileNames = childNode.children.map { it.name }.filter { it.endsWith(".7z") }.toSet()
            val localFileNameSelfMap = packages
                .associateBy { it.fileName }

            // Files on remote, no local
            val noIndexes = remoteFileNames
                .filter { !localFileNameSelfMap.containsKey(it) }
                .map { remoteFileName ->
                    InsertFileMismatchVo.noIndexMismatch(
                        fileName = remoteFileName,
                        child.name,
                        directoryID = child.id!!,
                    )
                }

            // Files have index, no storage
            val noStorage = localFileNameSelfMap
                .filter { !remoteFileNames.contains(it.key) }
                .map { (_, v) -> InsertFileMismatchVo.noStorageMismatch(v) }

            noIndexes + noStorage
        }.toList()
    }

    fun deleteAllRedundantFiles() {
        val redundantFiles = mapper.selectList(QueryFileMismatchVo(type = FileMismatchType.NO_INDEX.name))
        if (redundantFiles.isEmpty()) {
            return
        }

        redundantFiles.forEach {
            val fp = "${it.shardKey}/${it.fileName}"
            try {
                logger.debug { "Before deleting file: $fp" }
                storageService.delete(fp)
            } catch (ex: Exception) {
                logger.error(ex) { "Failed to delete file at $fp"}
            }
            logger.debug { "After deleteing file: $fp" }
        }

        mapper.deleteByType(FileMismatchType.NO_INDEX.name)
    }
}