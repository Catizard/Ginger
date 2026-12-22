package com.github.catizard.ginger.resource.model

import com.fasterxml.jackson.annotation.JsonIgnore
import com.fasterxml.jackson.annotation.JsonProperty
import com.github.catizard.ginger.util.HasPage
import com.github.catizard.ginger.util.PageRequest
import java.time.Instant

class ResourceFile(
    val id: Int = 0,
    val fileName: String,
    val fileSize: Long,
    val category: String,
    val directoryID: String,
    val sha256: String,
    val md5: String,
    val createTime: Instant = Instant.now(),
    val updateTime: Instant? = null,
) {
    // Make mybatis happy
    constructor(): this(fileName = "", fileSize = 0, category = "", directoryID = "", sha256 = "", md5 = "")
}

class QueryResourceFileVo(
    @JsonProperty("pageRequest")
    val page: PageRequest? = null,
): HasPage {
    @JsonIgnore
    override fun getPageRequest(): PageRequest? {
        return page
    }
}

class UploadFileInfoVo(
    val fileName: String,
    val clientType: String,
)