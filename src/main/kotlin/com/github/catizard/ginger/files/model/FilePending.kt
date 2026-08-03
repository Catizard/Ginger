package com.github.catizard.ginger.files.model

import com.github.catizard.ginger.song.model.SongData
import tools.jackson.databind.ObjectMapper
import java.time.Instant

class FilePending(
    val id: Int,
    val entryID: Int?,
    val type: String,
    val shardMD5: String,
    val fileName: String,
    val fileSize: Long,
    val fileManifest: Map<String, Int>,
    val diffSong: String,
    val status: String,
    val createTime: Instant
) {
    fun toFileEntryEntity(directoryID: String): FileEntry {
        return FileEntry(
            shardMD5 = this.shardMD5,
            fileName = this.fileName,
            fileSize = this.fileSize,
            fileManifest = this.fileManifest,
            directoryID = directoryID
        )
    }

    fun toUpdateFileEntry(directoryID: String): UpdateFileEntryVo {
        return UpdateFileEntryVo(
            id = this.entryID!!,
            shardMD5 = this.shardMD5,
            fileName = this.fileName,
            fileSize = this.fileSize,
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
    val fileSize: Long,
    val fileManifest: Map<String, Int>,
    val diffSong: List<DiffSongVo>,
    val status: FilePendingStatus,
    val createTime: Instant = Instant.now()
) {
    companion object {
        fun newFullyNewPackageRequest(candidate: RegisterPackageVo): InsertFilePendingVo {
            return InsertFilePendingVo(
                entryID = null,
                type = FilePendingType.FULLY_NEW,
                shardMD5 = candidate.shardMD5,
                fileName = candidate.fileName,
                fileSize = candidate.fileSize,
                fileManifest = candidate.fileManifest,
                status = FilePendingStatus.AWAIT,
                diffSong = candidate.models.map {
                    DiffSongVo(
                        DiffSongType.INSERT, SongData(entryID = -1, it)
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
                    .map { SongData(rhs.id, it) }
                    .map { DiffSongVo(DiffSongType.INSERT, it) }
            })

            diffSong.addAll(updateMD5s.flatMap { md5 ->
                lhs.models
                    .filter { it.md5 == md5 }
                    .map { SongData(rhs.id, it)}
                    .map { DiffSongVo(DiffSongType.UPDATE, it) }
            })

            diffSong.addAll(deleteMD5s.flatMap { md5 ->
                rhs.songs
                    .filter { it.md5 == md5 }
                    .map { DiffSongVo(DiffSongType.DELETE, it) }
            })

            return InsertFilePendingVo(
                entryID = rhs.id,
                type = FilePendingType.MIXES,
                shardMD5 = lhs.shardMD5,
                fileName = lhs.fileName,
                fileSize = lhs.fileSize,
                fileManifest = lhs.fileManifest,
                status = FilePendingStatus.AWAIT,
                diffSong = diffSong
            )
        }
    }

    fun toEntity(): FilePending {
        val om = ObjectMapper()
        return FilePending(
            id = 0,
            entryID = this.entryID,
            type = this.type.name,
            shardMD5 = this.shardMD5,
            fileName = this.fileName,
            fileSize = this.fileSize,
            fileManifest = this.fileManifest,
            diffSong = om.writeValueAsString(this.diffSong),
            status = this.status.name,
            createTime = this.createTime
        )
    }
}

class QueryFilePendingVo(

)

class DiffSongVo(
    val type: DiffSongType,
    val songData: SongData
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