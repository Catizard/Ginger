package com.github.catizard.ginger.files

import com.fasterxml.jackson.annotation.JsonIgnore
import com.fasterxml.jackson.annotation.JsonIgnoreProperties
import com.fasterxml.jackson.annotation.JsonProperty
import com.github.catizard.ginger.files.service.FilesService
import com.github.catizard.ginger.util.HasPage
import com.github.catizard.ginger.util.PageRequest
import org.springframework.web.util.UriUtils
import java.net.URLEncoder

data class FileEntry(
    val shardMD5: String,
    val fileName: String,
    val localDirectory: String,
    val fileSize: Long,
    val directoryID: String,
    val md5s: String
) {
    constructor(pkg: RegisterPackageVo): this(
        shardMD5 = pkg.shardMD5,
        fileName = pkg.fileName,
        localDirectory = pkg.localDirectory,
        fileSize = pkg.fileSize,
        directoryID = pkg.directoryID,
        md5s = pkg.md5s.joinToString(",")
    )
}

class QueryFileEntryVo(
    @JsonProperty("pageRequest")
    val page: PageRequest? = null,
    val fileNameLike: String? = null,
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

    @JsonProperty("MD5s")
    val md5s: List<String> = listOf()

    // TODO: Currently inner package entries are not maintained
    @JsonProperty("PackageEntries")
    val packageEntries: List<RegisterPackageEntryVo> = listOf()
}

@JsonIgnoreProperties(ignoreUnknown = true)
class RegisterPackageEntryVo {
    @JsonProperty("Title")
    val title: String = ""

    @JsonProperty("Artist")
    val artist: String = ""

    @JsonProperty("Genre")
    val genre: String = ""

    @JsonProperty("MD5")
    val md5: String = ""

    @JsonProperty("SHA256")
    val sha256: String = ""

    @JsonProperty("Type")
    val type: String = ""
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
        downloadURL = FilesService.buildDownloadURL(fileEntry.directoryID, fileEntry.fileName)
    )
}

