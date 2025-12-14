package com.github.catizard.ginger.cache

import com.github.catizard.ginger.lr2ir.LR2IRGhostDataListener
import com.github.catizard.ginger.lr2ir.LR2IRGhostDataVo
import com.github.catizard.ginger.lr2ir.LR2IRScoreData
import com.github.catizard.ginger.lr2ir.LR2IRScoreDataListener
import com.github.catizard.ginger.lr2ir.service.LR2IRService
import org.springframework.beans.factory.InitializingBean
import org.springframework.stereotype.Repository
import java.time.Instant

@Repository
class LR2IRCacheHistoryDao(val mapper: LR2IRCacheHistoryMapper) : InitializingBean, LR2IRScoreDataListener, LR2IRGhostDataListener {
    override fun afterPropertiesSet() {
        LR2IRService.registerScoreDataListener(this)
        LR2IRService.registerGhostDataListener(this)
    }

    fun queryCacheHistory(md5: String, playerId: String, source: LR2IRApiSource): LR2IRCacheHistory? {
        val history = mapper.select(md5, playerId, source.name)
        return history.firstOrNull()
    }

    override fun listen(md5: String, scores: List<LR2IRScoreData>) {
        queryCacheHistory(md5, "0", LR2IRApiSource.score)?.let {
            mapper.refreshTimestamp(it.id, Instant.now())
        } ?: mapper.insert(LR2IRCacheHistory(md5 = md5, playerId = "0", updateTime = Instant.now(), source = LR2IRApiSource.score.name))
    }

    override fun listen(md5: String, playerId: String, ghostDataVo: LR2IRGhostDataVo) {
        queryCacheHistory(md5, playerId, LR2IRApiSource.ghost)?.let {
            mapper.refreshTimestamp(it.id, Instant.now())
        } ?: mapper.insert(LR2IRCacheHistory(md5 = md5, playerId = playerId, updateTime = Instant.now(), source = LR2IRApiSource.ghost.name))
    }
}