package com.github.catizard.ginger.dict

import com.fasterxml.jackson.annotation.JsonIgnore
import com.fasterxml.jackson.annotation.JsonProperty
import com.github.catizard.ginger.util.HasPage
import com.github.catizard.ginger.util.PageRequest
import java.time.Instant

class DictType(
    val id: Int = 0,
    val code: String,
    val name: String,
    val status: Int = 0,
    val createTime: Instant = Instant.now(),
    val updateTime: Instant? = null
) {
    // Make mybatis happy
    constructor() : this(code = "", name = "")

    constructor(insertParam: InsertDictTypeVo): this(
        code = insertParam.code,
        name = insertParam.name,
    )
}

class DictData(
    val id: Int = 0,
    val typeID: Int,
    val value: String,
    val label: String,
    val order: Int,
    val createTime: Instant = Instant.now(),
    val updateTime: Instant? = null
) {
    // Make mybatis happy
    constructor() : this(typeID = 0, value = "", label = "", order = 0)

    constructor(insertParam: InsertDictDataVo): this(
        typeID = insertParam.typeID,
        value = insertParam.value,
        label = insertParam.label,
        order = insertParam.order,
    )
}

class QueryDictTypeVo(
    @JsonProperty("pageRequest")
    val page: PageRequest? = null,
) : HasPage {
    @JsonIgnore
    override fun getPageRequest(): PageRequest? {
        return page
    }
}

class QueryDictDataVo(
    @JsonProperty("pageRequest")
    val page: PageRequest? = null,
    val typeID: Int? = null,
) : HasPage {
    @JsonIgnore
    override fun getPageRequest(): PageRequest? {
        return page
    }
}

class InsertDictTypeVo(
    val name: String,
    val code: String,
)

class InsertDictDataVo(
    val typeID: Int,
    val value: String,
    val label: String,
    val order: Int,
)