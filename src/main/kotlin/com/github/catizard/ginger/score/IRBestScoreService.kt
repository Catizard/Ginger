package com.github.catizard.ginger.score

import com.github.catizard.ginger.lr2ir.LR2IRScoreData
import com.github.catizard.ginger.lr2ir.LR2IRScoreDataListener
import com.github.catizard.ginger.lr2ir.service.LR2IRService
import org.bouncycastle.asn1.pkcs.PKCSObjectIdentifiers.md5
import org.springframework.beans.factory.InitializingBean
import org.springframework.stereotype.Service

@Service
class IRBestScoreService(val mapper: IRBestScoreMapper): InitializingBean, LR2IRScoreDataListener {

    override fun afterPropertiesSet() {
        LR2IRService.registerScoreDataListener(this)
    }

    fun selectList(queryVo: IRBestScoreVo): List<IRBestScore> {
        return mapper.selectList(queryVo)
    }

    fun queryLR2Score(md5: String): List<IRBestScore> {
        return mapper.selectList(IRBestScoreVo(md5 = md5, source = "LR2"))
    }

    fun insertOrUpdate(irBestScore: IRBestScore): Boolean {
        if (irBestScore.md5.isEmpty() && irBestScore.sha256.isEmpty()) {
            throw IllegalArgumentException("Invalid score with no hash field provided")
        }
        val oldScore = if (!irBestScore.md5.isEmpty()) {
            mapper.queryScoreByMd5(irBestScore.md5, irBestScore.source)
        } else {
            mapper.queryScoreBySha256(irBestScore.sha256, irBestScore.source)
        }
        if (oldScore.isEmpty()) {
            mapper.insert(irBestScore)
        } else {
            // TODO: We need to check if this new score is better than the old one,
            //  rather than update it blindly
            mapper.updateBestScore(oldScore[0].id, irBestScore)
        }
        return oldScore.isEmpty()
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
                mapper.updateBestScore(playerIdToScore[score.id]?.id!!, IRBestScore(md5 = md5, score = score))
            } else {
                mapper.insert(IRBestScore(md5 = md5, score = score))
            }
        }
    }
}


