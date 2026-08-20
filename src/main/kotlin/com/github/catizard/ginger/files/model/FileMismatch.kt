package com.github.catizard.ginger.files.model

import com.fasterxml.jackson.annotation.JsonIgnore
import com.fasterxml.jackson.annotation.JsonProperty
import com.github.catizard.ginger.util.HasPage
import com.github.catizard.ginger.util.PageRequest

class FileMismatch(
    val id: Int = 0,
    val type: String,
    val fileName: String,
    val shardKey: String,
    val directoryID: String,
    val entryID: Int? = null
) {
    // Make mybatis happy
    constructor(): this(type = "ERROR", fileName = "ERROR", shardKey = "ERROR", directoryID = "ERROR", entryID = null)

    constructor(insert: InsertFileMismatchVo): this(
        type = insert.type.name,
        fileName = insert.fileName,
        shardKey = insert.shardKey,
        directoryID = insert.directoryID,
        entryID = insert.entryID
    )
}

class InsertFileMismatchVo(
    val type: FileMismatchType,
    val fileName: String,
    val shardKey: String,
    val directoryID: String,
    val entryID: Int?
) {
    companion object {
        fun noIndexMismatch(fileName: String, shardKey: String, directoryID: String): InsertFileMismatchVo {
            return InsertFileMismatchVo(
                type = FileMismatchType.NO_INDEX,
                fileName = fileName,
                shardKey = shardKey,
                directoryID = directoryID,
                entryID = null
            )
        }

        fun noStorageMismatch(fileEntry: FileEntry): InsertFileMismatchVo {
            return InsertFileMismatchVo(
                type = FileMismatchType.NO_STORAGE,
                fileName = fileEntry.fileName,
                shardKey = fileEntry.shardMD5.substring(0, 2),
                directoryID = fileEntry.directoryID,
                entryID = fileEntry.id
            )
        }
    }
}

class QueryFileMismatchVo(
    @JsonProperty("pageRequest")
    val page: PageRequest? = null,
    val type: String? = null,
): HasPage {
    @JsonIgnore
    override fun getPageRequest(): PageRequest? {
        return page
    }
}

enum class FileMismatchType {
    // The file is stored in storage but no index registered in server
    NO_INDEX,
    // Server has the index of the file but no actual storage can be found
    NO_STORAGE
}