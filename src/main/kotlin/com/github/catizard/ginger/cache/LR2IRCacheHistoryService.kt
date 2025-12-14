package com.github.catizard.ginger.cache

import org.springframework.stereotype.Service
import java.time.Instant
import java.time.temporal.ChronoUnit

@Service
class LR2IRCacheHistoryService(val dao: LR2IRCacheHistoryDao) {
    /**
     * Query do we have to trigger the actual score data query progress or not
     */
    fun needQueryScoreData(md5: String): Boolean {
        return dao.queryCacheHistory(md5, "0", LR2IRApiSource.score)?.let {
            expire(it.updateTime!!)
        } ?: true
    }

    /**
     * Query do we have to trigger the actual ghost data query progress or not
     */
    fun needQueryGhostData(md5: String, playerId: String): Boolean {
        return dao.queryCacheHistory(md5, playerId, LR2IRApiSource.ghost)?.let {
            expire(it.updateTime!!)
        } ?: true
    }

    private fun expire(p: Instant): Boolean {
        return ChronoUnit.DAYS.between(Instant.now(), p) > 1
    }
}