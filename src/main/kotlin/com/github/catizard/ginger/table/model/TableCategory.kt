package com.github.catizard.ginger.table.model

class TableCategory(
    var id: Int = 0,
    var name: String = "",
    var orderIndex: Int = 0,
) {
    constructor(category: InsertTableCategoryVo): this(
        name = category.name,
        orderIndex = category.orderIndex
    )
}

class QueryTableCategoryVo(

)

class UpdateTableCategoryVo(
    val id: Int = 0,
    val name: String,
    val orderIndex: Int
)

class InsertTableCategoryVo(
    val name: String,
    val orderIndex: Int = 0,
)

class UpdateSortsVo(
    val id: Int,
    val orderIndex: Int,
)

class BindCategoryToTableVo(
    val headerID: Int,
    val categoryID: Int
)