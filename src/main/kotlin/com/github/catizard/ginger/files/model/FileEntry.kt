package com.github.catizard.ginger.files.model

import com.fasterxml.jackson.annotation.JsonIgnore
import com.fasterxml.jackson.annotation.JsonIgnoreProperties
import com.fasterxml.jackson.annotation.JsonProperty
import com.github.catizard.ginger.files.service.FilesService
import com.github.catizard.ginger.song.model.SongData
import com.github.catizard.ginger.util.HasPage
import com.github.catizard.ginger.util.PageRequest
import java.time.Instant

data class FileEntry(
    val id: Int = 0,
    val shardMD5: String,
    val fileName: String,
    val fileSize: Long,
    val directoryID: String,
    val fileManifest: Map<String, Int>,
    val banned: Int = 0,
    val bannedReason: String = "",
    val createTime: Instant = Instant.now()
) {
    // Make mybatis happy
    constructor(): this(shardMD5 = "", fileName = "", fileSize = 0, directoryID = "", fileManifest = emptyMap())

    constructor(pkg: RegisterPackageVo): this(
        shardMD5 = pkg.shardMD5,
        fileName = pkg.fileName,
        fileSize = pkg.fileSize,
        fileManifest = pkg.fileManifest,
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

    // order
    val orderBy: String? = null,
    val orderDirection: String? = null,

    // query the packages that're potentially wrong
    val missingAnyAudio: Boolean = false,
    val noSabunInside: Boolean = false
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

    @JsonProperty("FileSize")
    val fileSize: Long = 0

    @JsonProperty("DirectoryID")
    val directoryID: String = ""

    @JsonProperty("Models")
    val models: List<RegisterModelVo> = emptyList()

    @JsonProperty("FileManifest")
    val fileManifest: Map<String, Int> = emptyMap()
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

    @JsonProperty("FileName")
    val fileName: String = ""

    @JsonProperty("Genre")
    val genre: String = ""

    @JsonProperty("backBMP")
    val backBMP: String = ""

    @JsonProperty("banner")
    val banner: String = ""

    @JsonProperty("BPM")
    val bpm: Double = 0.0

    @JsonProperty("MinBPM")
    val minBPM: Double = 0.0

    @JsonProperty("MaxBPM")
    val maxBPM: Double = 0.0

    @JsonProperty("Difficulty")
    val difficulty: Int = 0

    @JsonProperty("JudgeRank")
    val judgeRank: Int = 0

    @JsonProperty("JudgeRankType")
    val judgeRankType: String = ""

    @JsonProperty("Total")
    val total: Double = 0.0

    @JsonProperty("TotalType")
    val totalType: String = ""

    @JsonProperty("Mode")
    val mode: String = ""

    @JsonProperty("PlayLevel")
    val playLevel: String = ""

    @JsonProperty("Player")
    val player: Int = 0

    @JsonProperty("Preview")
    val preview: String = ""

    @JsonProperty("StageFile")
    val stageFile: String = ""

    @JsonProperty("Length")
    val length: Int = 0
}

data class FileEntryDto(
    val id: Int,
    val shardMD5: String,
    val fileName: String,
    val fileSize: Long,
    val directoryID: String,
    val fileManifest: Map<String, Int>,
    val banned: Int = 0,
    val bannedReason: String = "",
    val createTime: Instant? = null,
    val downloadURL: String,
    val songCount: Int,
    val songs: List<SongData> = emptyList(),
) {
    constructor(fileEntry: FileEntry, songs: List<SongData>, songCount: Int = songs.size, useCom: Boolean = false) : this(
        id = fileEntry.id,
        shardMD5 = fileEntry.shardMD5,
        fileName = fileEntry.fileName,
        fileSize = fileEntry.fileSize,
        fileManifest = fileEntry.fileManifest,
        directoryID = fileEntry.directoryID,
        banned = fileEntry.banned,
        bannedReason = fileEntry.bannedReason,
        createTime = fileEntry.createTime,
        downloadURL = FilesService.buildDownloadURL(fileEntry.directoryID, fileEntry.fileName, useCom = useCom),
        songCount = songCount,
        songs = songs,
    )
}

enum class FileEntryOrderColumns(
    val property: String,
    val column: String,
) {
    FILE_SIZE("fileSize", "file_size"),
    CREATE_TIME("createTime", "create_time");

    companion object {
        fun valueOf(orderBy: String?): FileEntryOrderColumns? {
            if (orderBy == null) return null
            return entries.find {
                it.property == orderBy
            }
        }
    }
}

class BanPackageVo(
    val id: Int,
    val bannedReason: String = "",
)