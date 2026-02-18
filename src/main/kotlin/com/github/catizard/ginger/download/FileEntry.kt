package com.github.catizard.ginger.download

import java.net.URLEncoder

data class FileEntry(
    val shardMD5: String,
    val fileName: String,
    val localDirectory: String,
    val fileSize: Long,
    val directoryID: String,
    val md5s: String
)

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

