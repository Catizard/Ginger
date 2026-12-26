package com.github.catizard.ginger.resource.service

import com.github.catizard.ginger.resource.mapper.ResourcePendingMapper
import com.github.catizard.ginger.resource.model.InsertResourcePendingVo
import com.github.catizard.ginger.resource.model.QueryResourceFileVo
import com.github.catizard.ginger.resource.model.QueryResourcePendingVo
import com.github.catizard.ginger.resource.model.RegisterResourceConfirmVo
import com.github.catizard.ginger.resource.model.RegisterResourceDto
import com.github.catizard.ginger.resource.model.RegisterResourceVo
import com.github.catizard.ginger.resource.model.ResourcePending
import com.github.catizard.ginger.resource.model.ResourcePendingStatus
import com.github.catizard.ginger.resource.model.ResourcePendingType
import com.github.catizard.ginger.util.PageResponse
import io.github.oshai.kotlinlogging.KotlinLogging
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import java.util.UUID

/**
 * A pending queue of registering resource files
 */
@Service
class ResourcePendingService(
    private val mapper: ResourcePendingMapper,
    private val resourceFileService: ResourceFileService,
) {
    companion object {
        private val logger = KotlinLogging.logger { }
    }

    fun insert(insertVo: InsertResourcePendingVo): Int {
        val entity = insertVo.toEntity()
        mapper.insert(entity)
        return entity.id
    }

    fun selectCount(queryVo: QueryResourcePendingVo): Int {
        return mapper.selectCount(queryVo)
    }

    fun selectList(queryVo: QueryResourcePendingVo): List<ResourcePending> {
        return mapper.selectList(queryVo)
    }

    fun pageList(queryVo: QueryResourcePendingVo): PageResponse<List<ResourcePending>> {
        val count = mapper.selectCount(queryVo)
        val pendings = mapper.selectList(queryVo)
        return PageResponse(queryVo, count, pendings)
    }

    /**
     * Start the process of uploading a resource file
     */
    @Transactional
    fun initialize(registerResourceVo: RegisterResourceVo): RegisterResourceDto {
        val insertVo = if (registerResourceVo.id != null) {
            prepareReupload(registerResourceVo)
        } else {
            prepareNewlyUpload(registerResourceVo)
        }
        val id = insert(insertVo)
        return RegisterResourceDto(id, insertVo.publicID)
    }

    /**
     * Confirm a upload request and commit the changes to the server
     *
     * WARNING: This function is locked on a single row
     */
    @Transactional
    fun confirm(confirmVo: RegisterResourceConfirmVo) {
        mapper.lockRow(confirmVo.id)
        val request = mapper.findByID(confirmVo.id)
            ?: throw IllegalArgumentException("Request ${confirmVo.id} doesn't exist")

        val requestStatus = ResourcePendingStatus.valueOf(request.status)
        if (requestStatus != ResourcePendingStatus.AWAIT) {
            logger.error { "Caught a request trying to confirm a pending request that's not awaiting a result" }
            throw IllegalArgumentException("Request ${confirmVo.id} is not expecting a result")
        }

        if (confirmVo.cert != request.publicID) {
            throw IllegalArgumentException("Request ${confirmVo.id} has an invalid certificate")
        }

        when (ResourcePendingType.valueOf(request.type)) {
            ResourcePendingType.NEW -> {
                resourceFileService.insert(request.toResourceFile())
            }
            ResourcePendingType.UPDATE -> {
                if (request.resourceID == null) {
                    throw IllegalArgumentException("Request ${confirmVo.id} marked as UPDATE request but has no resource file's id")
                }
                resourceFileService.findByID(request.resourceID)
                    ?: throw IllegalArgumentException("Request ${confirmVo.id} records a resource id: ${request.resourceID} that has no data relates to")
                resourceFileService.update(request.toResourceFile())
            }
        }

        mapper.markDone(request.id)
    }

    @Transactional
    fun cancel(id: Int) {
        mapper.lockRow(id)
        val request = mapper.findByID(id)
            ?: throw IllegalArgumentException("Request $id doesn't exist")

        val requestStatus = ResourcePendingStatus.valueOf(request.status)
        if (requestStatus != ResourcePendingStatus.AWAIT) {
            logger.error { "Caught a request trying to cancel a pending request that's not awaiting a result" }
            return
        }

        mapper.markCancel(id)
    }

    @Transactional
    fun deleteAllAwaitPendings() {
        mapper.deleteAllAwaitPendings()
    }

    private fun prepareReupload(registerResourceVo: RegisterResourceVo): InsertResourcePendingVo {
        val resourceID = registerResourceVo.id!!
        resourceFileService.findByID(resourceID)
            ?: throw IllegalArgumentException("Resource file: $resourceID doesn't exist")

        val collidedResources = resourceFileService.selectList(
            QueryResourceFileVo(
                resourceCategory = registerResourceVo.resourceCategory,
                resourceType = registerResourceVo.resourceType,
                fileName = registerResourceVo.fileName,
            )
        ).filter { it.id != resourceID }
        if (collidedResources.isNotEmpty()) {
            throw IllegalArgumentException(
                "File: ${registerResourceVo.fileName} under category: ${registerResourceVo.resourceCategory} " +
                    "and type: ${registerResourceVo.resourceType} is already existed"
            )
        }

        val existingPendings = mapper.selectList(
            QueryResourcePendingVo(
                status = ResourcePendingStatus.AWAIT.name,
                resourceID = resourceID,
            )
        )
        if (existingPendings.isNotEmpty()) {
            throw IllegalArgumentException("Resource file: $resourceID already has a pending request")
        }

        return registerResourceVo.toInsertPendingVo(
            resourceID = resourceID,
            type = ResourcePendingType.UPDATE,
            publicID = generatePublicID(),
        )
    }

    private fun prepareNewlyUpload(registerResourceVo: RegisterResourceVo): InsertResourcePendingVo {
        val existingResources = resourceFileService.selectList(
            QueryResourceFileVo(
                resourceCategory = registerResourceVo.resourceCategory,
                resourceType = registerResourceVo.resourceType,
                fileName = registerResourceVo.fileName,
            )
        )
        if (existingResources.isNotEmpty()) {
            throw IllegalArgumentException(
                "File: ${registerResourceVo.fileName} under category: ${registerResourceVo.resourceCategory} " +
                    "and type: ${registerResourceVo.resourceType} is already existed"
            )
        }

        val existingPendings = mapper.selectList(
            QueryResourcePendingVo(
                status = ResourcePendingStatus.AWAIT.name,
                resourceCategory = registerResourceVo.resourceCategory,
                resourceType = registerResourceVo.resourceType,
                fileName = registerResourceVo.fileName,
            )
        )
        if (existingPendings.isNotEmpty()) {
            throw IllegalArgumentException(
                "File: ${registerResourceVo.fileName} under category: ${registerResourceVo.resourceCategory} " +
                    "and type: ${registerResourceVo.resourceType} already has a pending request"
            )
        }

        return registerResourceVo.toInsertPendingVo(
            resourceID = null,
            type = ResourcePendingType.NEW,
            publicID = generatePublicID(),
        )
    }

    private fun RegisterResourceVo.toInsertPendingVo(
        resourceID: Int?,
        type: ResourcePendingType,
        publicID: String,
    ): InsertResourcePendingVo {
        return InsertResourcePendingVo(
            resourceID = resourceID,
            type = type,
            fileName = fileName,
            fileSize = fileSize,
            resourceCategory = resourceCategory,
            resourceType = resourceType,
            directoryID = directoryID,
            sha256 = sha256,
            md5 = md5,
            publicID = publicID,
        )
    }

    private fun generatePublicID(): String {
        return UUID.randomUUID().toString().substring(0, 8)
    }
}
