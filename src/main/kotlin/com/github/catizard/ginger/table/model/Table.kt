package com.github.catizard.ginger.table.model

import bms.table.DifficultyTable
import bms.table.DifficultyTableElement
import com.fasterxml.jackson.annotation.JsonIgnore
import com.fasterxml.jackson.annotation.JsonIgnoreProperties
import com.fasterxml.jackson.annotation.JsonProperty
import com.github.catizard.ginger.tags.ColorTag
import com.github.catizard.ginger.util.HasPage
import com.github.catizard.ginger.util.PageRequest

class TableImportURLVo(val url: String)

class TableImportDataVo(
    val header: TableHeader,
    val data: List<TableData>
)

class TableAppendDataVo(
    val data: List<TableData> = listOf()
)

class TableHeader(
    var id: Int = 0,
    var categoryID: Int = -1,
    val headerURL: String = "",
    val dataURL: String = "",
    val name: String = "",
    val originalURL: String = "",
    val symbol: String = "",
    val levelOrders: String = "",
    val dataCount: Int = 0,
    val missingCount: Int = 0,
    val type: String = "TABLE",
    val selfhostFlag: Boolean = false,
    val tagID: Int = -1,
) {
    constructor(table: DifficultyTable): this(
        headerURL = table.headerURL,
        dataURL = table.dataURL,
        name = table.name,
        originalURL = table.originalURL ?: "",
        symbol = table.symbol ?: "",
        levelOrders = table.levelOrder?.joinToString { "," } ?: "",
        type = "TABLE"
    )
}

class TableHeaderDto(
    var id: Int = 0,
    var categoryID: Int = 0,
    val headerURL: String = "",
    val dataURL: String = "",
    val name: String = "",
    val originalURL: String = "",
    val symbol: String = "",
    val levelOrders: String = "",
    val dataCount: Int = 0,
    val missingCount: Int = 0,
    val type: String = "",
    var categoryName: String? = null,
    var categoryOrder: Int? = null,
    val selfhostFlag: Boolean = false,
    val tagID: Int = -1,
    val tagName: String = "",
    val tagColor: String = "",
    val tagTextColor: String = "",
) {
    constructor(header: TableHeader, categoryName: String = "", categoryOrder: Int = 0, tag: ColorTag? = null): this(
        id = header.id,
        categoryID = header.categoryID,
        headerURL = header.headerURL,
        dataURL = header.dataURL,
        name = header.name,
        symbol = header.symbol,
        levelOrders = header.levelOrders,
        dataCount = header.dataCount,
        missingCount = header.missingCount,
        type = header.type,
        categoryName = categoryName,
        categoryOrder = categoryOrder,
        selfhostFlag = header.selfhostFlag,
        tagColor = tag?.tagColor ?: "",
        tagTextColor = tag?.tagTextColor ?: "",
    )

    /**
     * Set the category's name to 'Others' if this header is not related to any category
     */
    fun writeDefaultCategory() {
        if (categoryName == null) {
            categoryName = "Others"
            categoryOrder = Int.MAX_VALUE
        }
    }
}

@JsonIgnoreProperties(ignoreUnknown = true)
open class TableData {
    var id: Int = 0
    var headerID: Int = 0
    var songID: Int = 0
    var artist: String = ""
    var comment: String = ""
    var level: String = ""
    var sha256: String = ""
    var md5: String = ""
    var title: String = ""
    var url: String = ""
    var urlDiff: String = ""

    constructor()

    // This annotation here is necessary. Jackson will prefer the constructor with
    //  parameters and this behavior will lead to a fatal exception that is caused by
    //  the restriction of 'element' is non-null
    @JsonIgnore
    constructor(headerID: Int, element: DifficultyTableElement) {
        this.headerID = headerID
        this.artist = element.artist ?: ""
        this.comment = element.comment
        this.level = element.level
        this.sha256 = element.sha256 ?: ""
        this.md5 = element.md5 ?: ""
        this.title = element.title ?: ""
        this.url = element.url ?: ""
        this.urlDiff = element.urlDiff ?: ""
    }

    fun hasSameHash(rhs: TableData): Boolean  {
        return this.md5 == rhs.md5 && this.sha256 == rhs.sha256
    }
}

class DownloadableTableDataDto(
    var downloadURL: String,
    val shardMD5: String,
    val fileName: String,
    val fileSize: Long,
    val directoryID: String,
    val bpm: Double = 0.0,
    val minBPM: Double = 0.0,
    val maxBPM: Double = 0.0,
    val judgeRank: Int = 0,
    val judgeRankType: String = "",
    val total: Double = 0.0,
    val totalType: String = "",
    val notes: Int = 0,
    val entryName: String = "",
): TableData() {
    // This empty constructor is necessary for mybatis to work too
    constructor(): this(
        "", "", "", 0, ""
    )
}

class TableLevelEntry(
    val headerID: Int,
    val name: String,
    val level: String
)

class QueryTableHeaderVo(
    val type: String? = null,
    val headerIDs: List<Int>? = null
)

class QueryTableDataVo(
    @JsonProperty("pageRequest")
    val page: PageRequest? = null,
    val headerID: Int? = null,
    val level: String? = null,

    // Fuzzy search parameters
    val fuzzyKeyword: String? = null,
    val titleLike: String? = null,
    val artistLike: String? = null,
) : HasPage {
    @JsonIgnore
    override fun getPageRequest(): PageRequest? {
        return page
    }
}

class UpdateTableHeaderVo(
    val id: Int = 0,
    val name: String,
    val symbol: String,
)

class SwitchTableFlagsVo(
    val id: Int = 0,
    val type: Boolean = false,
    val selfhostFlag: Boolean = false,
)