package com.github.catizard.ginger.resource.model

import com.fasterxml.jackson.annotation.JsonIgnore
import com.fasterxml.jackson.annotation.JsonProperty
import com.github.catizard.ginger.util.HasPage
import com.github.catizard.ginger.util.PageRequest
import java.time.Instant

class ResourcePending(
    val id: Int = 0,
    val resourceID: Int? = null,
    val type: String,
    val fileName: String,
    val fileSize: Long,
    val resourceCategory: String,
    val resourceType: String,
    val directoryID: String,
    val sha256: String,
    val md5: String,
    val publicID: String,
    val status: String,
    val createTime: Instant = Instant.now(),
) {
    // Make mybatis happy
    constructor(): this(
        type = "",
        fileName = "",
        fileSize = 0,
        resourceCategory = "",
        resourceType = "",
        directoryID = "",
        sha256 = "",
        md5 = "",
        publicID = "",
        status = "",
    )

    fun toResourceFile(): ResourceFile {
        return ResourceFile(
            id = resourceID ?: 0,
            fileName = fileName,
            fileSize = fileSize,
            resourceCategory = resourceCategory,
            resourceType = resourceType,
            directoryID = directoryID,
            sha256 = sha256,
            md5 = md5,
            createTime = createTime,
            updateTime = if (resourceID != null) Instant.now() else null,
        )
    }
}

class InsertResourcePendingVo(
    val resourceID: Int?,
    val type: ResourcePendingType,
    val fileName: String,
    val fileSize: Long,
    val resourceCategory: String,
    val resourceType: String,
    val directoryID: String,
    val sha256: String,
    val md5: String,
    val publicID: String,
    val status: ResourcePendingStatus = ResourcePendingStatus.AWAIT,
    val createTime: Instant = Instant.now(),
) {
    fun toEntity(): ResourcePending {
        return ResourcePending(
            id = 0,
            resourceID = resourceID,
            type = type.name,
            fileName = fileName,
            fileSize = fileSize,
            resourceCategory = resourceCategory,
            resourceType = resourceType,
            directoryID = directoryID,
            sha256 = sha256,
            md5 = md5,
            publicID = publicID,
            status = status.name,
            createTime = createTime,
        )
    }
}

class QueryResourcePendingVo(
    @JsonProperty("pageRequest")
    val page: PageRequest? = null,
    val status: String? = null,
    val type: String? = null,
    val resourceID: Int? = null,
    val resourceCategory: String? = null,
    val resourceType: String? = null,
    val fileName: String? = null,
    val createTimeStart: Instant? = null,
    val createTimeEnd: Instant? = null,
    val withinStatus: List<String>? = null,
    val fileNameLike: String? = null,
): HasPage {
    @JsonIgnore
    override fun getPageRequest(): PageRequest? {
        return page
    }
}

enum class ResourcePendingType {
    NEW,
    UPDATE,
}

enum class ResourcePendingStatus {
    AWAIT,
    DONE,
    CANCEL,
}
