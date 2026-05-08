package com.github.catizard.ginger

import com.github.catizard.ginger.lr2ir.service.LR2IRCrawlingService
import org.springframework.boot.test.context.SpringBootTest
import kotlin.test.Test

@SpringBootTest
class LR2IRCrawlerServiceTest(
    private val service: LR2IRCrawlingService
) {

    @Test
    fun contextLoads() {

    }

    @Test
    fun testCrawlingScoreData() {
        service.crawlScoreData()
    }
}