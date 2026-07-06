package com.github.catizard.ginger.files

import com.fasterxml.jackson.annotation.JsonIgnore
import com.fasterxml.jackson.annotation.JsonIgnoreProperties
import com.fasterxml.jackson.annotation.JsonProperty
import com.github.catizard.ginger.files.service.FilesService
import com.github.catizard.ginger.song.model.SongData
import com.github.catizard.ginger.util.HasPage
import com.github.catizard.ginger.util.PageRequest

data class FileEntry(
    val id: Int = 0,
    val shardMD5: String,
    val fileName: String,
    val localDirectory: String,
    val fileSize: Long,
    val directoryID: String,
) {
    // Make mybatis happy
    constructor(): this(shardMD5 = "", fileName = "", localDirectory = "", fileSize = 0, directoryID = "")

    constructor(pkg: RegisterPackageVo): this(
        shardMD5 = pkg.shardMD5,
        fileName = pkg.fileName,
        localDirectory = pkg.localDirectory,
        fileSize = pkg.fileSize,
        directoryID = pkg.directoryID,
    )
}

/**
 * Query object for table file_entries
 */
class QueryFileEntryVo(
    @JsonProperty("pageRequest")
    val page: PageRequest? = null,

    // fuzzy fields
    val fileNameLike: String? = null,
    val titleLike: String? = null,
    val artistLike: String? = null,
    // fuzzyKeyword is equals to use fileNameLike, titleLike and artistLike at the same time
    val fuzzyKeyword: String? = null,

    // difficult table related
    val tableID: Int? = null,

    val md5: String? = null,
    val directoryID: String? = null,
    val md5s: List<String>? = null,
) : HasPage {
    @JsonIgnore
    override fun getPageRequest(): PageRequest? {
        return page
    }
}

@JsonIgnoreProperties(ignoreUnknown = true)
class RegisterPackageVo {
    @JsonProperty("ShardMD5")
    val shardMD5: String = ""

    @JsonProperty("PackageName")
    val fileName: String = ""

    @JsonProperty("LocalDirectory")
    val localDirectory: String = ""

    @JsonProperty("FileSize")
    val fileSize: Long = 0

    @JsonProperty("DirectoryID")
    val directoryID: String = ""

    @JsonProperty("Models")
    val models: List<RegisterModelVo> = emptyList()
}

@JsonIgnoreProperties(ignoreUnknown = true)
class RegisterModelVo {
    @JsonProperty("MD5")
    val md5: String = ""

    @JsonProperty("SHA256")
    val sha256: String = ""

    @JsonProperty("Title")
    val title: String = ""

    @JsonProperty("SubTitle")
    val subTitle: String = ""

    @JsonProperty("Artist")
    val artist: String = ""

    @JsonProperty("SubArtist")
    val subArtist: String = ""
}

data class FileEntryDto(
    val id: Int,
    val shardMD5: String,
    val fileName: String,
    val fileSize: Long,
    val directoryID: String,
    val downloadURL: String,
    val songs: List<SongData> = emptyList(),
) {
    constructor(fileEntry: FileEntry, songs: List<SongData>, baseURL: String) : this(
        id = fileEntry.id,
        shardMD5 = fileEntry.shardMD5,
        fileName = fileEntry.fileName,
        fileSize = fileEntry.fileSize,
        directoryID = fileEntry.directoryID,
        downloadURL = FilesService.buildDownloadURL(fileEntry.directoryID, fileEntry.fileName),
        songs = songs,
    )
}

