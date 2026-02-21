package com.github.catizard.ginger.download

import com.fasterxml.jackson.annotation.JsonIgnore
import com.fasterxml.jackson.annotation.JsonProperty
import com.github.catizard.ginger.util.HasPage
import com.github.catizard.ginger.util.PageRequest
import java.net.URLEncoder

data class FileEntry(
    val shardMD5: String,
    val fileName: String,
    val localDirectory: String,
    val fileSize: Long,
    val directoryID: String,
    val md5s: String
)

class QueryFileEntryVo(
    @JsonProperty("pageRequest")
    val page: PageRequest? = null,
    val fileNameLike: String? = null,
    val md5: String? = null,
) : HasPage {
    @JsonIgnore
    override fun getPageRequest(): PageRequest? {
        return page
    }
}

data class FileEntryDto(
    val shardMD5: String,
    val fileName: String,
    val fileSize: Long,
    val directoryID: String,
    val md5s: String,
    val downloadURL: String
) {
    constructor(fileEntry: FileEntry, baseURL: String) : this(
        shardMD5 = fileEntry.shardMD5,
        fileName = fileEntry.fileName,
        fileSize = fileEntry.fileSize,
        directoryID = fileEntry.directoryID,
        md5s = fileEntry.md5s,
        downloadURL = "${baseURL}/${fileEntry.directoryID}/${URLEncoder.encode(fileEntry.fileName, Charsets.UTF_8)}"
    )
}

