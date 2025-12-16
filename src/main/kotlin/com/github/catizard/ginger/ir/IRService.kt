package com.github.catizard.ginger.ir

import com.github.catizard.ginger.score.IRBestScore
import com.github.catizard.ginger.score.IRBestScoreService
import com.github.catizard.ginger.score.IRBestScoreVo
import org.springframework.stereotype.Service

@Service
class IRService(val irBestScoreService: IRBestScoreService) {
    /**
     * Import one score submission from Ginger-IR
     *
     * TODO: We need to register the chart data in this function, currently we haven't implemented
     *  the chart management module yet
     *
     * @return true if this score is received, otherwise means this score is discarded
     */
    fun importIRScore(record: IRPlayRecord): Boolean {
        irBestScoreService.insertOrUpdate(IRBestScore(client = record.client, playerId = record.account, score = record.scoreData))
        return true
    }

    fun queryChartScore(queryVo: IRChartScoreQueryVo): List<IRBestScore> {
        // TODO: source
        return irBestScoreService.selectList(IRBestScoreVo(sha256 = queryVo.chartData.sha256, playerId = queryVo.playerData?.id, source = "LR2ED"))
    }
}
