package com.github.catizard.ginger.files

import java.util.Date

class HealthReportDto(
    val fileCount: Int,
    val missCount: Int,
    val processDate: Date,
    val inDatabaseButNotStorage: List<String>,
    val inStorageButNotDatabase: List<String>,
) {
    constructor(inStorageButNotDatabase: List<String>, inDatabaseButNotStorage: List<String>): this(
        fileCount = 0,
        missCount = inDatabaseButNotStorage.size + inStorageButNotDatabase.size,
        processDate = Date(),
        inDatabaseButNotStorage = inDatabaseButNotStorage,
        inStorageButNotDatabase = inStorageButNotDatabase
    )
}