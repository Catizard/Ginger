package com.github.catizard.ginger.lr2ir.service

import com.github.catizard.ginger.cache.LR2IRCacheHistoryService
import com.github.catizard.ginger.lr2ir.LR2IRGhostData
import com.github.catizard.ginger.lr2ir.LR2IRGhostDataListener
import com.github.catizard.ginger.lr2ir.LR2IRScoreDataListener
import com.github.catizard.ginger.score.IRBestScore
import com.github.catizard.ginger.score.IRBestScoreService
import io.github.oshai.kotlinlogging.KotlinLogging
import org.springframework.stereotype.Service

@Service
class LR2IRService(
    val cacheHistoryService: LR2IRCacheHistoryService,
    val bestScoreService: IRBestScoreService,
    val ghostDataService: LR2IRGhostDataService,
    val crawlerService: LR2IRCrawlingService
) {
    companion object {
        private val logger = KotlinLogging.logger { }

        private val scoreDataListeners: MutableList<LR2IRScoreDataListener> = mutableListOf()
        fun registerScoreDataListener(scoreDataListener: LR2IRScoreDataListener) {
            scoreDataListeners.add(scoreDataListener)
        }

        private val ghostDataListeners: MutableList<LR2IRGhostDataListener> = mutableListOf()
        fun registerGhostDataListener(ghostDataListener: LR2IRGhostDataListener) {
            ghostDataListeners.add(ghostDataListener)
        }
    }

    /**
     * Query lr2ir score data
     *
     * @param md5 chart's md5 hash
     */
    fun getScoreData(md5: String): List<IRBestScore> {
        synchronized(md5.intern()) {
            if (cacheHistoryService.needQueryScoreData(md5 = md5)) {
                logger.info { "Need query score data again for $md5" }
                val rawScores = crawlerService.fetchScoreData(md5 = md5)
                scoreDataListeners.forEach { it.listen(md5, rawScores) }
                return rawScores.map { IRBestScore(md5 = md5, score = it) }
            }
            return bestScoreService.queryLR2Score(md5 = md5)
        }
    }

    /**
     * Query lr2ir ghost data
     *
     * @param md5 chart's md5 hash
     * @param playerId lr2ir user's id
     */
    fun getGhostData(md5: String, playerId: String): LR2IRGhostData {
        synchronized((md5 + playerId).intern()) {
            if (cacheHistoryService.needQueryGhostData(md5 = md5, playerId = playerId)) {
                logger.info { "Need query ghost data again for md5=$md5 and playerId=$playerId" }
                val ghostDataVo = crawlerService.fetchGhostData(md5 = md5, playerId = playerId)
                // TODO: Separate cache history insert and ghost data insert is actually a bad idea.
                //  They needs to be protected in one transaction
                ghostDataListeners.forEach { it.listen(md5, playerId, ghostDataVo) }
                return LR2IRGhostData(md5 = md5, playerId = playerId, ghostDataVo = ghostDataVo)
            }
            return ghostDataService.queryGhostData(md5 = md5, playerId = playerId)!!
        }
    }
}