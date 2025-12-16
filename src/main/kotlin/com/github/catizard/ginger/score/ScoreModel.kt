package com.github.catizard.ginger.score

import com.github.catizard.ginger.ir.IRPlayRecord
import com.github.catizard.ginger.ir.IRScoreData
import com.github.catizard.ginger.lr2ir.LR2IRScoreData
import java.time.Instant

data class IRBestScore(
    val id: Int = 0,
    val sha256: String,
    val md5: String,
    val playerId: String,
    // NOTE: playerName is equal to playerId when source is raja or its variants.
    val playerName: String,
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
    constructor(md5: String, score: LR2IRScoreData): this(
        sha256 = "",
        md5 = md5,
        playerId = score.id,
        playerName = score.name,
        clear = score.clear,
        source = "LR2",
        epg = score.pgreat,
        egr = score.great,
        minbp = score.minbp,
    )

    constructor(client: String, playerId: String, score: IRScoreData): this(
        sha256 = score.sha256,
        md5 = "",
        playerId = playerId,
        playerName = playerId,
        clear = 0, // TODO: Raja's clear field is a string other than an integer
        source = if (client.contains("Endless Dream")) "LR2ED" else "LR2Oraja",
        epg = score.epg,
        lpg = score.lpg,
        egr = score.egr,
        lgr = score.lgr,
        egd = score.egd,
        lgd = score.lgd,
        ebd = score.ebd,
        lbd = score.lbd,
        ems = score.ems,
        lms = score.lms,
        minbp = score.minbp,
        device = score.deviceType,
        notes = score.notes,
        combo = score.maxcombo,
    )
}

data class IRBestScoreVo(
    val md5: String? = null,
    val sha256: String? = null,
    val playerId: String? = null,
    val source: String? = null
)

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