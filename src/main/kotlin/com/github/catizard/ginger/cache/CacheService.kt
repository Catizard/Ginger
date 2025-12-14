package com.github.catizard.ginger.cache

import com.github.catizard.ginger.lr2ir.LR2IRGhostDataVo
import com.github.catizard.ginger.lr2ir.LR2IRScoreData
import com.github.catizard.ginger.lr2ir.LR2IRScoreDataListener
import com.github.catizard.ginger.lr2ir.service.LR2IRService
import io.github.oshai.kotlinlogging.KotlinLogging
import org.springframework.beans.factory.InitializingBean
import org.springframework.stereotype.Service
import java.util.concurrent.ConcurrentHashMap

/**
 * This is an in-memory storage cache implementation. It's written to test the idea first. It has been replaced
 * by mysql storage now. Will be deleted in the future
 */
@Service
class CacheService : LR2IRScoreDataListener, InitializingBean {
    companion object {
        private val logger = KotlinLogging.logger { }
        private const val LR2IR_SCORE_DATA_KEY_PREFIX = "LR2IRScoreData#"
        private fun getLR2IRScoreDataCacheKey(md5: String) = LR2IR_SCORE_DATA_KEY_PREFIX + md5
        private const val LR2IR_GHOST_DATA_KEY_PREFIX = "LR2IRGhostData"
        private fun getLR2IRGhostDataCacheKey(md5: String, lr2irUserId: Int) = "${LR2IR_GHOST_DATA_KEY_PREFIX}#$md5#$lr2irUserId"
    }

    // TODO: This memory cache should have a fixed size
    private val memoryCache: MutableMap<String, Any> = ConcurrentHashMap()
    // TODO: Add redis cache if needed

    override fun afterPropertiesSet() {
        LR2IRService.registerScoreDataListener(this)
    }

    fun getLR2IRScoreDataCache(md5: String): List<LR2IRScoreData>? {
        return getCache(getLR2IRScoreDataCacheKey(md5))?.also {
            logger.info { "Cache hit for LR2IR score data, md5: $md5" }
        } as List<LR2IRScoreData>?
    }

    fun getLR2IRGhostDataCache(md5: String, lr2irUserId: Int): LR2IRGhostDataVo? {
        return getCache(getLR2IRGhostDataCacheKey(md5, lr2irUserId))?.also {
            logger.info { "Cache hit for LR2IR ghost data, md5: $md5, lr2ir user id: $lr2irUserId" }
        } as LR2IRGhostDataVo?
    }

    fun setLR2IRGhostDataCache(md5: String, lr2irUserId: Int, data: LR2IRGhostDataVo) {
        putCache(getLR2IRGhostDataCacheKey(md5, lr2irUserId), data)
    }

    override fun listen(md5: String, scores: List<LR2IRScoreData>) {
        logger.info { "Putting new cache result of LR2IR score data for chart: $md5" }
        putCache(getLR2IRScoreDataCacheKey(md5), scores)
    }

    private fun getCache(key: String): Any? = memoryCache[key]

    private fun putCache(key: String, data: Any) {
        memoryCache[key] = data
    }
}
