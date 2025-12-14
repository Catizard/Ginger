package com.github.catizard.ginger.cache

import java.time.Instant

enum class LR2IRApiSource {
    score,
    ghost
}

data class LR2IRCacheHistory(
    val id: Int = 0,
    val md5: String,
    val playerId: String,
    val lastStatus: Int = 0,
    val failCount: Int = 0,
    val source: String,
    val createTime: Instant = Instant.now(),
    val updateTime: Instant? = null,
)