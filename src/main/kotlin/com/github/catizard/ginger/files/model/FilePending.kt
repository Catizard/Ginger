package com.github.catizard.ginger.files.model

import com.fasterxml.jackson.annotation.JsonIgnore
import com.fasterxml.jackson.annotation.JsonProperty
import com.github.catizard.ginger.song.model.SongData
import com.github.catizard.ginger.util.HasPage
import com.github.catizard.ginger.util.PageRequest
import tools.jackson.databind.ObjectMapper
import java.time.Instant

class FilePending(
    val id: Int,
    val entryID: Int?,
    val type: String,
    val shardMD5: String,
    val fileName: String,
    val fileManifest: Map<String, Int>,
    val diffSong: String,
    val publicID: String,
    val bannerName: String,
    val backBMPName: String,
    val stageFileName: String,
    val status: String,
    val createTime: Instant
) {
    // Make mybatis happy
    constructor(): this(
        id = -1,
        entryID = null,
        type = "",
        shardMD5 = "",
        fileName = "",
        fileManifest = mapOf(),
        diffSong = "",
        publicID = "",
        bannerName = "",
        backBMPName = "",
        stageFileName = "",
        status = "",
        createTime = Instant.now()
    )

    fun toFileEntryEntity(directoryID: String, fileSize: Long): FileEntry {
        return FileEntry(
            shardMD5 = this.shardMD5,
            fileName = this.fileName,
            fileSize = fileSize,
            fileManifest = this.fileManifest,
            publicID = this.publicID,
            bannerName = this.bannerName,
            backBMPName = this.backBMPName,
            stageFileName = this.stageFileName,
            directoryID = directoryID
        )
    }

    fun toUpdateFileEntry(directoryID: String, fileSize: Long): UpdateFileEntryVo {
        return UpdateFileEntryVo(
            id = this.entryID!!,
            shardMD5 = this.shardMD5,
            fileName = this.fileName,
            fileSize = fileSize,
            fileManifest = this.fileManifest,
            directoryID = directoryID,
        )
    }
}

class InsertFilePendingVo(
    val entryID: Int?,
    val type: FilePendingType,
    val shardMD5: String,
    val fileName: String,
    val fileManifest: Map<String, Int>,
    val publicID: String,
    val diffSong: List<DiffSongVo>,
    val bannerName: String,
    val backBMPName: String,
    val stageFileName: String,
    val status: FilePendingStatus,
    val createTime: Instant = Instant.now()
) {
    companion object {
        fun newFullyNewPackageRequest(candidate: RegisterPackageVo, publicID: String): InsertFilePendingVo {
            return InsertFilePendingVo(
                entryID = null,
                type = FilePendingType.FULLY_NEW,
                shardMD5 = candidate.shardMD5,
                fileName = candidate.fileName,
                fileManifest = candidate.fileManifest,
                publicID = publicID,
                bannerName = candidate.bannerFileName,
                backBMPName = candidate.backBMPFileName,
                stageFileName = candidate.stageFileName,
                status = FilePendingStatus.AWAIT,
                diffSong = candidate.models.map {
                    DiffSongVo(
                        DiffSongType.INSERT, SongData(0, entryID = -1, it)
                    )
                },
            )
        }

        fun newMixedPackageRequest(lhs: RegisterPackageVo, rhs: FileEntryDto): InsertFilePendingVo {
            val diffSong = mutableListOf<DiffSongVo>()
            val wantMD5s = lhs.models.map { it.md5 }.toSet()
            val inHandMD5s = rhs.songs.map { it.md5 }.toSet()

            // The new md5 is not present in the server => new value
            val insertMD5s = wantMD5s.filter { wantMD5 -> !inHandMD5s.contains(wantMD5) }
            // The new md5 is also present in the server => update value
            val updateMD5s = wantMD5s.filter { wantMD5 -> inHandMD5s.contains(wantMD5)}
            // The md5 on server is not present in the new package => delete value
            // NOTE: This branch is actually untriggerable, by the design of validation before uploading that we
            //  never accept a upload request that tries to upload a "smaller set"
            val deleteMD5s = inHandMD5s.filter { inHandMD5 -> !wantMD5s.contains(inHandMD5) }

            diffSong.addAll(insertMD5s.flatMap { md5 ->
                lhs.models
                    .filter { it.md5 == md5 }
                    .map { SongData(0, rhs.id, it) }
                    .map { DiffSongVo(DiffSongType.INSERT, it) }
            })

            diffSong.addAll(updateMD5s.flatMap { md5 ->
                lhs.models
                    .filter { it.md5 == md5 }
                    .map {
                        val relatedSong = rhs.songs.find { song -> song.md5 == it.md5 }
                        SongData(relatedSong!!.id, rhs.id, it)
                    }
                    .map { DiffSongVo(DiffSongType.UPDATE, it) }
            })

            diffSong.addAll(deleteMD5s.flatMap { md5 ->
                rhs.songs
                    .filter { it.md5 == md5 }
                    .map { DiffSongVo(DiffSongType.DELETE, it) }
            })

            return InsertFilePendingVo(
                entryID = rhs.id,
                publicID = rhs.publicID,
                type = FilePendingType.MIXES,
                shardMD5 = lhs.shardMD5,
                fileName = lhs.fileName,
                fileManifest = lhs.fileManifest,
                bannerName = lhs.bannerFileName,
                backBMPName = lhs.backBMPFileName,
                stageFileName = lhs.stageFileName,
                status = FilePendingStatus.AWAIT,
                diffSong = diffSong
            )
        }
    }

    fun toEntity(objectMapper: ObjectMapper): FilePending {
        return FilePending(
            id = 0,
            entryID = this.entryID,
            type = this.type.name,
            shardMD5 = this.shardMD5,
            fileName = this.fileName,
            fileManifest = this.fileManifest,
            diffSong = objectMapper.writeValueAsString(this.diffSong),
            publicID = this.publicID,
            bannerName = this.bannerName,
            backBMPName = this.backBMPName,
            stageFileName = this.stageFileName,
            status = this.status.name,
            createTime = this.createTime
        )
    }
}

class QueryFilePendingVo(
    @JsonProperty("pageRequest")
    val page: PageRequest? = null,
    val status: String? = null,
    val type: String? = null,
    val createTimeStart: Instant? = null,
    val createTimeEnd: Instant? = null,
    val withinStatus: List<String>? = null,
    val fileNameLike: String? = null,
): HasPage {
    @JsonIgnore
    override fun getPageRequest(): PageRequest? {
        return page
    }
}

data class DiffSongVo(
    val type: DiffSongType = DiffSongType.INSERT,
    val songData: SongData = SongData()
)

enum class FilePendingType {
    FULLY_NEW,
    MIXES,
}

enum class FilePendingStatus {
    AWAIT,
    DONE,
    CANCEL,
}

enum class DiffSongType {
    INSERT,
    UPDATE,
    DELETE
}