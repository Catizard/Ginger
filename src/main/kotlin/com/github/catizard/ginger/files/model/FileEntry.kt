package com.github.catizard.ginger.files.model

import com.fasterxml.jackson.annotation.JsonIgnore
import com.fasterxml.jackson.annotation.JsonIgnoreProperties
import com.fasterxml.jackson.annotation.JsonProperty
import com.github.catizard.ginger.song.model.MinimalSongDataDto
import com.github.catizard.ginger.song.model.SongData
import com.github.catizard.ginger.util.HasPage
import com.github.catizard.ginger.util.PageRequest
import java.time.Instant
import java.util.*

data class FileEntry(
    val id: Int = 0,
    val shardMD5: String,
    val fileName: String,
    val fileSize: Long,
    val directoryID: String,
    val accessCount: Int = 0,
    val fileManifest: Map<String, Int>,
    val banned: Int = 0,
    val bannedReason: String = "",
    val publicID: String = "",
    val bannerName: String = "",
    val backBMPName: String = "",
    val stageFileName: String = "",
    val createTime: Instant = Instant.now(),
    val updateTime: Instant? = null
) {
    // Make mybatis happy
    constructor(): this(shardMD5 = "", fileName = "", fileSize = 0, directoryID = "", fileManifest = emptyMap())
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
    val ids: List<Int>? = null,

    // order
    val orderBy: String? = null,
    val orderDirection: String? = null,

    // query the packages that're potentially wrong
    val missingAnyAudio: Boolean = false,
    val noSabunInside: Boolean = false,

    val useDirectURL: Boolean = true,
) : HasPage {
    @JsonIgnore
    override fun getPageRequest(): PageRequest? {
        return page
    }
}

class UpdateFileEntryVo(
    val id: Int,
    val shardMD5: String? = null,
    val fileName: String? = null,
    val fileSize: Long? = null,
    val directoryID: String? = null,
    val fileManifest: Map<String, Int>? = null,
    val updateTime: Instant = Instant.now()
)

@JsonIgnoreProperties(ignoreUnknown = true)
class RegisterPackageVo (
    @JsonProperty("ShardMD5")
    val shardMD5: String = "",

    @JsonProperty("PackageName")
    val fileName: String = "",

    @JsonProperty("FileSize")
    val fileSize: Long = 0,

    @JsonProperty("DirectoryID")
    val directoryID: String = "",

    @JsonProperty("Models")
    val models: List<RegisterModelVo> = emptyList(),

    @JsonProperty("FileManifest")
    val fileManifest: Map<String, Int> = emptyMap(),

    @JsonProperty("BannerFileName")
    val bannerFileName: String = "",

    @JsonProperty("BackBMPFileName")
    val backBMPFileName: String = "",

    @JsonProperty("StageFileName")
    val stageFileName: String = "",
)

@JsonIgnoreProperties(ignoreUnknown = true)
class RegisterModelVo (
    @JsonProperty("md5")
    val md5: String = "",

    @JsonProperty("sha256")
    val sha256: String = "",

    @JsonProperty("title")
    val title: String = "",

    @JsonProperty("subTitle")
    val subTitle: String = "",

    @JsonProperty("artist")
    val artist: String = "",

    @JsonProperty("subArtist")
    val subArtist: String = "",

    @JsonProperty("fileName")
    val fileName: String = "",

    @JsonProperty("genre")
    val genre: String = "",

    @JsonProperty("backBMP")
    val backBMP: String = "",

    @JsonProperty("banner")
    val banner: String = "",

    @JsonProperty("bpm")
    val bpm: Double = 0.0,

    @JsonProperty("minBPM")
    val minBPM: Double = 0.0,

    @JsonProperty("maxBPM")
    val maxBPM: Double = 0.0,

    @JsonProperty("difficulty")
    val difficulty: Int = 0,

    @JsonProperty("judgeRank")
    val judgeRank: Int = 0,

    @JsonProperty("judgeRankType")
    val judgeRankType: String = "",

    @JsonProperty("total")
    val total: Double = 0.0,

    @JsonProperty("totalType")
    val totalType: String = "",

    @JsonProperty("mode")
    val mode: String = "",

    @JsonProperty("playLevel")
    val playLevel: String = "",

    @JsonProperty("player")
    val player: Int = 0,

    @JsonProperty("preview")
    val preview: String = "",

    @JsonProperty("stageFile")
    val stageFile: String = "",

    @JsonProperty("length")
    val length: Int = 0,

    @JsonProperty("notes")
    val notes: Int = 0,
)

class RegisterCheckVo(
    val id: Int,
    val models: List<RegisterModelVo>,
)

enum class RegisterCheckStatus {
    @JsonProperty("FullyComplete")
    FULLY_COMPLETE,
    @JsonProperty("FullyMissing")
    FULLY_MISSING,
    @JsonProperty("SelfConflict")
    SELF_CONFLICT,
    @JsonProperty("Duplicate")
    DUPLICATE,
    @JsonProperty("Superset")
    SUPERSET,
    @JsonProperty("Conflict")
    CONFLICT,
}

class RegisterCheckDto(
    val id: Int,
    val publicID: String,
    val shardMD5: String,
    val status: RegisterCheckStatus,
    val fileName: String = "",
    val md5s: List<String> = emptyList(),
    // Only meaningful when status is DUPLICATE
    val overlayFileEntryIDs: List<Int> = emptyList(),
)

class RegisterInitializeDto(
    val id: Int,
    val cert: String,
)

class RegisterConfirmVo(
    val id: Int,
    val cert: String,
    val directoryID: String,
    val fileSize: Long,
)

data class FileEntryDto(
    val id: Int,
    val shardMD5: String,
    val fileName: String,
    val fileSize: Long,
    val directoryID: String,
    val accessCount: Int,
    val fileManifest: Map<String, Int>,
    val banned: Int = 0,
    val bannedReason: String = "",
    val publicID: String = "",
    val bannerName: String = "",
    val backBMPName: String = "",
    val stageFileName: String = "",
    val createTime: Instant? = null,
    val downloadURL: String,
    val bannerURL: String,
    val backBMPURL: String,
    val stageFileURL: String,
    val songCount: Int,
    val songs: List<SongData> = emptyList(),
) {
    constructor(
        fileEntry: FileEntry,
        songs: List<SongData>,
        songCount: Int = songs.size,
        downloadURL: String,
        bannerURL: String = "",
        backBMPURL: String = "",
        stageFileURL: String = "",
    ) : this(
        id = fileEntry.id,
        shardMD5 = fileEntry.shardMD5,
        fileName = fileEntry.fileName,
        fileSize = fileEntry.fileSize,
        fileManifest = fileEntry.fileManifest,
        accessCount = fileEntry.accessCount,
        directoryID = fileEntry.directoryID,
        banned = fileEntry.banned,
        bannedReason = fileEntry.bannedReason,
        publicID = fileEntry.publicID,
        bannerName = fileEntry.bannerName,
        backBMPName = fileEntry.backBMPName,
        stageFileName = fileEntry.stageFileName,
        createTime = fileEntry.createTime,
        downloadURL = downloadURL,
        bannerURL = bannerURL,
        backBMPURL = backBMPURL,
        stageFileURL = stageFileURL,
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

class UpdateImageFilesVo(
    val id: Int,
    val bannerFileName: String? = null,
    val backBMPFileName: String? = null,
    val stageFileName: String? = null
)

data class MinimalFileEntryDto(
    val id: Int,
    val shardMD5: String,
    val fileName: String,
    val directoryID: String,
    var songs: List<MinimalSongDataDto> = emptyList(),
)