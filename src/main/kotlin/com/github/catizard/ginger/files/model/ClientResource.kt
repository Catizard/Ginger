package com.github.catizard.ginger.files.model

import com.fasterxml.jackson.annotation.JsonIgnore
import com.fasterxml.jackson.annotation.JsonProperty
import com.github.catizard.ginger.util.HasPage
import com.github.catizard.ginger.util.PageRequest
import java.time.Instant

class ClientResource(
    val id: Int = 0,
    val fileName: String,
    val fileSize: Long,
    val clientType: String,
    val directoryID: String,
    val sha256: String,
    val md5: String,
    val createTime: Instant = Instant.now(),
    val updateTime: Instant? = null,
) {
    // Make mybatis happy
    constructor(): this(fileName = "", fileSize = 0, clientType = "", directoryID = "", sha256 = "", md5 = "")
}

class QueryClientResourceVo(
    @JsonProperty("pageRequest")
    val page: PageRequest? = null,
): HasPage {
    @JsonIgnore
    override fun getPageRequest(): PageRequest? {
        return page
    }
}