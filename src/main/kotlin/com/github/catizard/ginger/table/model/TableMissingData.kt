package com.github.catizard.ginger.table.model

import com.fasterxml.jackson.annotation.JsonIgnore
import com.fasterxml.jackson.annotation.JsonProperty
import com.github.catizard.ginger.util.HasPage
import com.github.catizard.ginger.util.PageRequest

class TableMissingData(
    var id: Int = 0,
    var headerID: Int = 0,
    var headerName: String = "",
    var headerSymbol: String = "",
    var artist: String = "",
    var comment: String = "",
    var level: String = "",
    var sha256: String = "",
    var md5: String = "",
    var title: String = "",
    var url: String = "",
    var urlDiff: String = "",
)

class QueryTableMissingDataVo(
    @JsonProperty("pageRequest")
    val page: PageRequest? = null,
    val headerID: Int? = null,
    val level: String? = null,
    val urlStrategy: String? = null,
    val titleLike: String? = null,
) : HasPage {
    @JsonIgnore
    override fun getPageRequest(): PageRequest? {
        return page
    }
}

enum class QueryTableMissingDataStrategy {
    // Don't show the charts that provides no url
    HIDE_NO_URL,
    // Don't show the entry that provides a diff url (which means you need the original song)
    HIDE_SABUN,
    // Show all charts no matter what
    SHOW_ALL,
}