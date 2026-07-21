package com.github.catizard.ginger.files.model

import com.fasterxml.jackson.annotation.JsonIgnore
import com.fasterxml.jackson.annotation.JsonProperty
import com.github.catizard.ginger.util.HasPage
import com.github.catizard.ginger.util.PageRequest
import java.time.Instant

class FileLog(
    val id: Int = 0,
    val type: String,
    val fileSize: Long,
    val fileName: String,
    val createTime: Instant = Instant.now()
) {
    // Make mybatis happy
    constructor(): this(0, "", 0, "")
}

class QueryFileLogVo (
    @JsonProperty("pageRequest")
    val page: PageRequest? = null,
): HasPage {
    @JsonIgnore
    override fun getPageRequest(): PageRequest? {
       return page
    }
}