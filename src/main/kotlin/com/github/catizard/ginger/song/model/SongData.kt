package com.github.catizard.ginger.song.model

class SongData(
    val id: Int = 0,
    val md5: String = "",
    val sha256: String = "",
    var entryID: Int = 0,
    val title: String = "",
    val subTitle: String = "",
    val artist: String = "",
    val subArtist: String = "",
    val keyMode: String = "",
) {
}