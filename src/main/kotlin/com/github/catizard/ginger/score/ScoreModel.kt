package com.github.catizard.ginger.score

import com.github.catizard.ginger.lr2ir.LR2IRScoreData
import java.time.Instant

data class IRBestScore(
    val id: Int = 0,
    val sha256: String,
    val md5: String,
    val playerId: String,
    val clear: Int,
    val epg: Int = 0,
    val lpg: Int = 0,
    val egr: Int = 0,
    val lgr: Int = 0,
    val egd: Int = 0,
    val lgd: Int = 0,
    val ebd: Int = 0,
    val lbd: Int = 0,
    val epr: Int = 0,
    val lpr: Int = 0,
    val ems: Int = 0,
    val lms: Int = 0,
    val notes: Int = 0,
    val combo: Int = 0,
    val minbp: Int = 0,
    val device: String = "NL",
    val source: String = "LR2",
    val createTime: Instant = Instant.now(),
    val updateTime: Instant? = null,
) {
    constructor(id: Int = 0, md5: String, score: LR2IRScoreData): this(
        id = id,
        sha256 = "",
        md5 = md5,
        playerId = score.id,
        clear = score.clear,
        source = "LR2",
        epg = score.pgreat,
        egr = score.great,
        minbp = score.minbp,
    )
}

data class IRScoreLog(
    val id: Int,
    val sha256: String,
    val md5: String,
    val clear: Int,
    val epg: Int = 0,
    val lpg: Int = 0,
    val egr: Int = 0,
    val lgr: Int = 0,
    val egd: Int = 0,
    val lgd: Int = 0,
    val ebd: Int = 0,
    val lbd: Int = 0,
    val epr: Int = 0,
    val lpr: Int = 0,
    val ems: Int = 0,
    val lms: Int = 0,
    val notes: Int = 0,
    val combo: Int = 0,
    val minbp: Int = 0,
    val device: String = "NL",
    val source: String = "LR2",
    val createTime: Instant = Instant.now(),
    val updateTime: Instant? = null,
)