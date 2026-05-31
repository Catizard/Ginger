package com.github.catizard.ginger.table.model

import com.fasterxml.jackson.annotation.JsonProperty

object TableExportHelper {
    fun constructHeaderURL(header: TableHeader): String {
        return "https://gingerrush.com/api/v1/table/meta/header/${header.id}.json"
    }

    fun constructDataURL(header: TableHeader): String {
        return "https://gingerrush.com/api/v1/table/meta/data/${header.id}.json"
    }
}

class TableHeaderExportDto(
    val name: String = "",
    val symbol: String = "",
    @JsonProperty("header_url")
    val headerURL: String = "",
    @JsonProperty("data_url")
    val dataURL: String = "",
) {
    constructor(header: TableHeader): this(
        header.name,
        header.symbol,
        TableExportHelper.constructDataURL(header),
        TableExportHelper.constructDataURL(header)
    )
}

class TableDataExportDto(
    val level: String = "",
    val sha256: String = "",
    val md5: String = "",
    val title: String = "",
) {
    constructor(data: TableData): this(
        level = data.level,
        sha256 = data.sha256,
        md5 = data.md5,
        title = data.title,
    )
}