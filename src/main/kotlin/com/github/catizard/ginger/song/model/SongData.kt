package com.github.catizard.ginger.song.model

import com.github.catizard.ginger.files.model.RegisterModelVo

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
) {

    constructor(entryID: Int, registerModelVo: RegisterModelVo): this(
        md5 = registerModelVo.md5,
        sha256 = registerModelVo.sha256,
        title = registerModelVo.title,
        subTitle = registerModelVo.subTitle,
        artist = registerModelVo.artist,
        subArtist = registerModelVo.subArtist,
        fileName = registerModelVo.fileName,
        entryID = entryID,
    )
}

class QuerySongDataVo(
    val entryID: Int? = null,
    val entryIDs: List<Int>? = null,

    // fuzzy fields
    val titleLike: String? = null,
    val artistLike: String? = null,
    // fuzzyKeyword is equals to use titleLike and artistLike at the same time
    val fuzzyKeyword: String? = null,
) {

}