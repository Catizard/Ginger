package com.github.catizard.ginger.table.model

class TableCategory(
    var id: Int = 0,
    var name: String = "",
    var orderIndex: Int = 0,
)

class UpdateSortsVo(
    val id: Int,
    val orderIndex: Int,
)