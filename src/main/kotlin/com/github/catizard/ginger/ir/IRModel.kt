package com.github.catizard.ginger.ir

import com.github.catizard.ginger.score.IRBestScore

data class IRResponse<T>(
    val success: Boolean,
    val message: String,
    val data: T
)

data class IRLoginVo(
    val id: String,
    val password: String
)

data class IRScoreData(
    val sha256: String,
    val lntype: Int,
    val player: String,
    val clear: String,
    val date: Long,
    val epg: Int,
    val lpg: Int,
    val egr: Int,
    val lgr: Int,
    val egd: Int,
    val lgd: Int,
    val ebd: Int,
    val lbd: Int,
    val epr: Int,
    val lpr: Int,
    val ems: Int,
    val lms: Int,
    val avgjudge: Long,
    val maxcombo: Int,
    val notes: Int,
    val passnotes: Int,
    val minbp: Int,
    val option: Int,
    val seed: Long,
    val assist: Int,
    val gauge: Int,
    val deviceType: String,
    val judgeAlgorithm: String,
    val rule: String,
    val skin: String?,
) {
    constructor(score: IRBestScore): this(
        sha256 = score.sha256,
        lntype = 0,
        player = score.playerName,
        // TODO: Convert this shit
        clear = "Easy",
        // TODO: Record correct timestamp in score
        date = score.updateTime?.epochSecond ?: 0,
        epg = score.epg,
        lpg = score.lpg,
        egr = score.egr,
        lgr = score.lgr,
        egd = score.egd,
        lgd = score.lgd,
        ebd = score.ebd,
        lbd = score.lbd,
        epr = score.epr,
        lpr = score.lpr,
        ems = score.ems,
        lms = score.lms,
        // TODO: What the fuck is this
        avgjudge = 0,
        maxcombo = score.combo,
        notes = score.notes,
        // TODO: What the fuck is this again?
        passnotes = 0,
        minbp = score.minbp,
        // TODO: OK OK I KNOW
        option = 0,
        // TODO: Not again???
        seed = 0,
        // TODO: WTF
        assist = 0,
        // TODO: I'm done
        gauge = 0,
        deviceType = score.device,
        // TODO: ????
        judgeAlgorithm = "",
        // TODO: ????
        rule = "",
        // NO NOBODY CARES ABOUT THIS GET OFF
        skin = null,
    )

    val exscore: Int
        get() = (this.epg + this.lpg) * 2 + this.egr + this.lgr
}

data class IRChartData (
    val md5: String? = null,
    val sha256: String? = null,
    val title: String? = null,
    val subtitle: String? = null,
    val genre: String? = null,
    val artist: String? = null,
    val subartist: String? = null,
    val url: String? = null,
    val appendurl: String? = null,
    val level: Int = 0,
    val total: Int = 0,
    val mode: PlayMode? = null,
    val lntype: Int = 0,
    val judge: Int = 0,
    val minbpm: Int = 0,
    val maxbpm: Int = 0,
    val notes: Int = 0,
    val hasUndefinedLN: Boolean = false,
    val hasLN: Boolean = false,
    val hasCN: Boolean = false,
    val hasHCN: Boolean = false,
    val hasMine: Boolean = false,
    val hasRandom: Boolean = false,
    val hasStop: Boolean = false,
    val values: MutableMap<String?, String?>? = null
)

data class IRPlayerData(
    val id: String,
    val name: String,
    val rank: String = ""
)

data class IRPlayRecord(
    val chartData: IRChartData,
    val scoreData: IRScoreData,
    val client: String,
    val account: String
)

data class IRChartScoreQueryVo(
    val playerData: IRPlayerData? = null,
    val chartData: IRChartData,
)

data class IRCourseScoreQueryVo(
    val playerData: IRPlayerData? = null,
    // TODO: val courseData: IRCourseData,
)

enum class PlayMode(val id: Int, hint: String, player: Int, key: Int, scratchKey: Array<Int>) {
    BEAT_5K(5, "beat-5k", 1, 6, arrayOf(5)),
    BEAT_7K(7, "beat-7k", 1, 8, arrayOf(7)),
    BEAT_10K(10, "beat-10k", 2, 12, arrayOf(5, 11)),
    BEAT_14K(14, "beat-14k", 2, 16, arrayOf(7, 15)),
    POPN_5K(9, "popn-5k", 1, 5, arrayOf(0)),
    POPN_9K(9, "popn-9k", 1, 9, arrayOf(0)),
    KEYBOARD_24K(25, "keyboard-24k", 1, 26, arrayOf(24, 25)),
    KEYBOARD_24K_DOUBLE(50, "keyboard-24k-double", 2, 52, arrayOf(24, 25, 50, 51));
}
