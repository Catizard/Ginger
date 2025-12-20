package com.github.catizard.ginger.ir

import com.github.catizard.ginger.lr2ir.service.LR2IRService
import com.github.catizard.ginger.score.IRBestScore
import com.github.catizard.ginger.score.IRBestScoreService
import com.github.catizard.ginger.score.IRBestScoreVo
import org.springframework.stereotype.Service

@Service
class IRService(val irBestScoreService: IRBestScoreService, val lr2irService: LR2IRService) {
    /**
     * Import one score submission from Ginger-IR
     *
     * TODO: We need to register the chart data in this function, currently we haven't implemented
     *  the chart management module yet
     *
     * @return true if this score is received, otherwise means this score is discarded
     */
    fun importIRScore(record: IRPlayRecord): Boolean {
        // NOTE: Call `getScoreData` to sync the lr2ir data
        lr2irService.getScoreData(md5 = record.chartData.md5)
        irBestScoreService.insertOrUpdate(IRBestScore(client = record.client, playerId = record.account, score = record.scoreData, md5 = record.chartData.md5))
        return true
    }

    fun queryChartScore(queryVo: IRChartScoreQueryVo): List<IRBestScore> {
        // NOTE: Call `getScoreData` to sync the lr2ir data
        lr2irService.getScoreData(md5 = queryVo.chartData.md5)
        return irBestScoreService.selectList(IRBestScoreVo(
            sha256 = queryVo.chartData.sha256,
            md5 = queryVo.chartData.md5,
            playerId = queryVo.playerData?.id)
        )
    }
}
