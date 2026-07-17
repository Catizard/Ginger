package com.github.catizard.ginger.table.model

class SpecialTable(
    val id: Int = 0,
    val headerID: Int
) {
}

class QuerySpecialTableVo(
)

class SpecialTableDto(
    val id: Int,
    val headerID: Int,
    val tableName: String,
    val tableType: String
)