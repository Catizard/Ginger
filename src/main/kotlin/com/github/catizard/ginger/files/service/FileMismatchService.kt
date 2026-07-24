package com.github.catizard.ginger.files.service

import com.github.catizard.ginger.files.mapper.FileEntryMapper
import com.github.catizard.ginger.files.model.InsertFileMismatchVo
import com.github.catizard.ginger.files.model.QueryFileEntryVo
import com.github.catizard.ginger.reconcile.ReconcileRunService
import com.github.catizard.ginger.reconcile.ReconcileRunType
import com.github.catizard.ginger.reconcile.mapper.ReconcileRunMapper
import com.github.catizard.ginger.storage.service.StorageService
import org.springframework.stereotype.Service
import kotlin.collections.component1
import kotlin.collections.component2

@Service
class FileMismatchService(
    val storageService: StorageService,
    val reconcileRunMapper: ReconcileRunMapper,
    val fileEntryMapper: FileEntryMapper,
    val reconcileRunService: ReconcileRunService
) {

    /**
     * Audit the files from storage and in database, saving th result into the database
     */
    fun auditFiles() {
        TODO()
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
        val rootNode = storageService.fsGetRoot()

        return rootNode.children.flatMap { child ->
            if (child.type != "dir") {
                return listOf()
            }

            val childNode = storageService.fsGetNode(child.path)
            val packages = fileEntryMapper.selectList(QueryFileEntryVo(directoryID = child.id))

            val remoteFileNames = childNode.children.map { it.name }.toSet()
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
                .filter { remoteFileNames.contains(it.key) }
                .map { (_, v) -> InsertFileMismatchVo.noStorageMismatch(v) }

            noIndexes + noStorage
        }.toList()
    }
}