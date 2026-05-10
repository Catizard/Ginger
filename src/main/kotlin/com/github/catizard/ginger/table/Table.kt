package com.github.catizard.ginger.table

import bms.table.DifficultyTable
import bms.table.DifficultyTableElement
import com.fasterxml.jackson.annotation.JsonIgnore
import com.fasterxml.jackson.annotation.JsonIgnoreProperties
import com.fasterxml.jackson.annotation.JsonProperty
import com.github.catizard.ginger.util.HasPage
import com.github.catizard.ginger.util.PageRequest

class TableImportURLVo(val url: String)

class TableImportDataVo(
    val header: TableHeader = TableHeader(),
    val data: List<TableData> = listOf()
)

class TableAppendDataVo(
    val data: List<TableData> = listOf()
)

class TableHeader(
    var id: Int = 0,
    val headerURL: String = "",
    val dataURL: String = "",
    val name: String = "",
    val originalURL: String = "",
    val symbol: String = "",
    val levelOrders: String = "",
    val dataCount: Int = 0,
    val missingCount: Int = 0,
) {
    constructor(table: DifficultyTable): this(
        headerURL = table.headerURL,
        dataURL = table.dataURL,
        name = table.name,
        originalURL = table.originalURL ?: "",
        symbol = table.symbol ?: "",
        levelOrders = table.levelOrder?.joinToString { "," } ?: ""
    )
}

open class TableData {
    var id: Int = 0
    var headerID: Int = 0
    var artist: String = ""
    var comment: String = ""
    var level: String = ""
    var sha256: String = ""
    var md5: String = ""
    var title: String = ""
    var url: String = ""

    constructor() {

    }

    constructor(headerID: Int, element: DifficultyTableElement) {
        this.headerID = headerID
        this.artist = element.artist ?: ""
        this.comment = element.comment
        this.level = element.level
        this.sha256 = element.sha256 ?: ""
        this.md5 = element.md5 ?: ""
        this.title = element.title ?: ""
        this.url = element.url ?: ""
    }
}

class DownloadableTableDataDto(
    var downloadURL: String,
    val shardMD5: String,
    val fileName: String,
    val fileSize: Long,
    val directoryID: String,
): TableData() {
}

class TableLevelEntry(
    val headerID: Int,
    val name: String,
    val level: String
)

class QueryTableHeaderVo(

)

class QueryTableDataVo(
    @JsonProperty("pageRequest")
    val page: PageRequest? = null,
    val headerID: Int? = null,
    val level: String? = null
) : HasPage {
    @JsonIgnore
    override fun getPageRequest(): PageRequest? {
        return page
    }
}