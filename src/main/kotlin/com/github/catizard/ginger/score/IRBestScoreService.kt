package com.github.catizard.ginger.score

import com.github.catizard.ginger.lr2ir.LR2IRScoreData
import com.github.catizard.ginger.lr2ir.LR2IRScoreDataListener
import com.github.catizard.ginger.lr2ir.service.LR2IRService
import org.springframework.beans.factory.InitializingBean
import org.springframework.stereotype.Service

@Service
class IRBestScoreService(val mapper: IRBestScoreMapper): InitializingBean, LR2IRScoreDataListener {

    override fun afterPropertiesSet() {
        LR2IRService.registerScoreDataListener(this)
    }

    fun queryLR2Score(md5: String): List<IRBestScore> {
        return mapper.queryScoreByMd5(md5, "LR2")
    }

    override fun listen(md5: String, scores: List<LR2IRScoreData>) {
        val oldScores = mapper.queryScoreByMd5(md5, "LR2")
        val playerIdToScore = oldScores.associateBy { it.playerId }
//        val (updateScores, insertScores) = scores.shunt { isDuplicated(it) }
        // TODO: I need updateBatch and insertBatch
//        insertScores.forEach { insertScore -> mapper.insert(IRBestScore(md5, insertScore)) }
//        updateScores.forEach { updateScore -> mapper }
        scores.forEach { score ->
            if (playerIdToScore.containsKey(score.id)) {
                mapper.updateBestScore(IRBestScore(id = playerIdToScore[score.id]?.id!!, md5 = md5, score = score))
            } else {
                mapper.insert(IRBestScore(md5 = md5, score = score))
            }
        }
    }
}


