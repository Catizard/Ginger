package com.github.catizard.ginger.song.model

import com.fasterxml.jackson.annotation.JsonIgnore
import com.fasterxml.jackson.annotation.JsonProperty
import com.github.catizard.ginger.files.model.RegisterModelVo
import com.github.catizard.ginger.util.HasPage
import com.github.catizard.ginger.util.PageRequest

class SongData(
    val id: Int = 0,
    val md5: String = "",
    val sha256: String = "",
    val fileName: String = "",
    var entryID: Int = 0,
    val title: String = "",
    val subTitle: String = "",
    val artist: String = "",
    val subArtist: String = "",
    val genre: String = "",
    val backBMP: String = "",
    val banner: String = "",
    val bpm: Double = 0.0,
    val minBPM: Double = 0.0,
    val maxBPM: Double = 0.0,
    val difficulty: Int = 0,
    val judgeRank: Int = 0,
    val judgeRankType: String = "",
    val total: Double = 0.0,
    val totalType: String = "",
    val mode: String = "",
    val playLevel: String = "",
    val player: Int = 0,
    val preview: String = "",
    val stageFile: String = "",
    val length: Int = 0,
    val notes: Int = 0,
) {
    constructor(entryID: Int, registerModelVo: RegisterModelVo): this(
        md5 = registerModelVo.md5,
        sha256 = registerModelVo.sha256,
        title = registerModelVo.title,
        subTitle = registerModelVo.subTitle,
        artist = registerModelVo.artist,
        subArtist = registerModelVo.subArtist,
        fileName = registerModelVo.fileName,
        genre = registerModelVo.genre,
        backBMP = registerModelVo.backBMP,
        bpm = registerModelVo.bpm,
        minBPM = registerModelVo.minBPM,
        maxBPM = registerModelVo.maxBPM,
        difficulty = registerModelVo.difficulty,
        judgeRank = registerModelVo.judgeRank,
        judgeRankType = registerModelVo.judgeRankType,
        total = registerModelVo.total,
        totalType = registerModelVo.totalType,
        mode = registerModelVo.mode,
        playLevel = registerModelVo.playLevel,
        player = registerModelVo.player,
        preview = registerModelVo.preview,
        stageFile = registerModelVo.stageFile,
        length = registerModelVo.length,
        entryID = entryID,
        notes = registerModelVo.notes,
    )
}

class QuerySongDataVo(
    @JsonProperty("pageRequest")
    val page: PageRequest? = null,

    val entryID: Int? = null,
    val entryIDs: List<Int>? = null,

    // fuzzy fields
    val titleLike: String? = null,
    val artistLike: String? = null,
    // fuzzyKeyword is equals to use titleLike and artistLike at the same time
    val fuzzyKeyword: String? = null,

    val md5s: List<String>? = null,
): HasPage {
    @JsonIgnore
    override fun getPageRequest(): PageRequest? {
        return page
    }
}