package com.github.catizard.ginger.lr2ir.service

import com.github.catizard.ginger.cache.LR2IRCacheHistoryService
import com.github.catizard.ginger.lr2ir.*
import com.github.catizard.ginger.score.IRBestScore
import com.github.catizard.ginger.score.IRBestScoreService
import io.github.oshai.kotlinlogging.KotlinLogging
import kotlinx.serialization.serializer
import nl.adaptivity.xmlutil.serialization.XML
import nl.adaptivity.xmlutil.serialization.XmlConfig
import org.springframework.http.HttpHeaders
import org.springframework.http.converter.StringHttpMessageConverter
import org.springframework.stereotype.Service
import org.springframework.web.client.RestClient
import org.springframework.web.client.body
import java.io.FileNotFoundException
import java.nio.charset.Charset
import java.nio.charset.StandardCharsets

@Service
class LR2IRService(val cacheHistoryService: LR2IRCacheHistoryService, val bestScoreService: IRBestScoreService, val ghostDataService: LR2IRGhostDataService) {
    companion object {
        private val logger = KotlinLogging.logger { }

        private const val LR2IR_SERVICE_URL = "http://dream-pro.info/~lavalse/LR2IR/2"
        private const val QUERY_SCORE_API = "/getrankingxml.cgi"
        private const val QUERY_GHOST_API = "/getghost.cgi"

        private val restClient: RestClient = RestClient.builder()
            .baseUrl(LR2IR_SERVICE_URL)
            .configureMessageConverters {
                it.addCustomConverter(StringHttpMessageConverter(Charset.forName("SHIFT-JIS")))
            }
            .defaultHeaders {
                it.add(HttpHeaders.CONTENT_TYPE, "application/x-www-form-urlencoded")
                it.add(HttpHeaders.CONNECTION, "close")
            }
            .build()

        private val xml = XML {
            XmlConfig.Companion.IGNORING_UNKNOWN_CHILD_HANDLER
        }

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
//            if (cacheHistoryService.needQueryScoreData(md5 = md5)) {
                logger.info { "Need query score data again for $md5" }
                val rawScores = doGetScoreData(md5 = md5)
                return rawScores.map { IRBestScore(md5 = md5, score = it) }
//            }
//            return bestScoreService.queryLR2Score(md5 = md5)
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
                val ghostDataVo = doGetGhostData(md5 = md5, playerId = playerId)
                return LR2IRGhostData(md5 = md5, playerId = playerId, ghostDataVo = ghostDataVo)
            }
            return ghostDataService.queryGhostData(md5 = md5, playerId = playerId)!!
        }
    }

    /**
     * Send real http request to get score data from lr2ir service
     *
     * TODO: The endpoint this function used doesn't return the full score data back! It only has `PGreat`, `Great`
     * and `MinBP`. If we want the full data we need to scrape the html response from lr2ir
     * @param md5 chart's md5 hash
     * @throws java.io.FileNotFoundException when failed to send http request or no response from lr2ir
     */
    @Throws(FileNotFoundException::class)
    private fun doGetScoreData(md5: String): List<LR2IRScoreData> {
        // TODO: Check md5 here
        val queryChart = LR2IRSongData(md5 = md5, id = 114328)
        val resp: String = try {
            restClient.post()
                .uri(QUERY_SCORE_API)
                .body(queryChart.toURLEncodeForm())
                .retrieve()
                .body<String>() ?: throw FileNotFoundException()
        } catch (e: Exception) {
            e.printStackTrace()
            throw FileNotFoundException()
        }

        val xmlData = resp.trim().substring(1).replace("<lastupdate></lastupdate>", "")
        val ranking = xml.decodeFromString(serializer<LR2IRRanking>(), xmlData)

        val scores = ranking.score
        scoreDataListeners.forEach { it.listen(md5, scores) }
        return scores
    }

    /**
     * Send real http request to get ghost data from lr2ir service
     *
     * @param md5 chart's md5 hash
     * @param lr2irUserId lr2ir user's id
     */
    private fun doGetGhostData(md5: String, playerId: String): LR2IRGhostDataVo {
        // TODO: Check md5 here
        val resp: String = try {
            restClient.get()
                .uri("${QUERY_GHOST_API}?songmd5=${md5}&mode=top&targetid=${playerId}")
                .retrieve()
                .body<String>() ?: throw FileNotFoundException()
        } catch (e: Exception) {
            e.printStackTrace()
            throw FileNotFoundException()
        }

        // [name],[option],[seed],[ghost],
        val csvData = resp.trim().split(",")
        if (csvData.size != 5) {
            logger.error { "Unexpected ghost response from lr2ir: $resp" }
            // TODO: Maybe a different exception type
            throw FileNotFoundException()
        }
        val name = csvData[0]
        val option = Integer.parseInt(csvData[1])
        val seed = Integer.parseInt(csvData[2])
        val ghost = csvData[3]

        // TODO: Separate cache history insert and ghost data insert is actually a bad idea.
        //  They needs to be protected in one transaction
        val ghostData = LR2IRGhostDataVo(name, option, seed, ghost)
        ghostDataListeners.forEach { it.listen(md5, playerId, ghostData) }
        return ghostData
    }
}