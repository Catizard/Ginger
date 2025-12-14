package com.github.catizard.ginger.lr2ir

import com.github.catizard.ginger.cache.CacheService
import io.github.oshai.kotlinlogging.KotlinLogging
import kotlinx.serialization.serializer
import nl.adaptivity.xmlutil.serialization.XML
import nl.adaptivity.xmlutil.serialization.XmlConfig
import org.springframework.http.HttpHeaders
import org.springframework.stereotype.Service
import org.springframework.web.client.RestClient
import org.springframework.web.client.body
import java.io.FileNotFoundException

@Service
class LR2IRService(val cacheService: CacheService) {
    companion object {
        private val logger = KotlinLogging.logger { }

        private const val LR2IR_SERVICE_URL = "http://dream-pro.info/~lavalse/LR2IR/2"
        private const val QUERY_SCORE_API = "/getrankingxml.cgi"
        private const val QUERY_GHOST_API = "/getghost.cgi"

        private val restClient: RestClient = RestClient.builder()
            .baseUrl(LR2IR_SERVICE_URL)
            .defaultHeaders {
                it.add(HttpHeaders.CONTENT_TYPE, "application/x-www-form-urlencoded")
                it.add(HttpHeaders.CONNECTION, "close")
            }
            .build()

        private val xml = XML {
            XmlConfig.IGNORING_UNKNOWN_CHILD_HANDLER
        }

        private val listener: MutableList<LR2IRScoreDataListener> = mutableListOf()
        fun registerScoreDataListener(scoreDataListener: LR2IRScoreDataListener) {
            listener.add(scoreDataListener)
        }
    }

    /**
     * Query lr2ir score data
     *
     * @param md5 chart's md5 hash
     */
    fun getScoreData(md5: String): List<LR2IRScoreData> {
        return cacheService.getLR2IRScoreDataCache(md5) ?: doGetScoreData(md5)
    }

    /**
     * Query lr2ir ghost data
     *
     * @param md5 chart's md5 hash
     * @param lr2irUserId lr2ir user's id
     */
    fun getGhostData(md5: String, lr2irUserId: Int): LR2IRGhostData {
        return cacheService.getLR2IRGhostDataCache(md5, lr2irUserId) ?: doGetGhostData(md5, lr2irUserId)
    }

    /**
     * Query score data from lr2ir service
     *
     * TODO: The endpoint this function used doesn't return the full score data back! It only has `PGreat`, `Great`
     * and `MinBP`. If we want the full data we need to scrape the html response from lr2ir
     * @param md5 chart's md5 hash
     * @throws FileNotFoundException when failed to send http request or no response from lr2ir
     */
    @Throws(FileNotFoundException::class)
    private fun doGetScoreData(md5: String): List<LR2IRScoreData> {
        // TODO: Check md5 here
        val queryChart = LR2IRSongData(md5 = md5, id = "114328")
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
        listener.forEach { it.listen(md5, scores) }
        return scores
    }

    /**
     * Query ghost data from lr2ir service
     *
     * @param md5 chart's md5 hash
     * @param lr2irUserId lr2ir user's id
     */
    private fun doGetGhostData(md5: String, lr2irUserId: Int): LR2IRGhostData {
        // TODO: Check md5 here
        val resp: String = try {
            restClient.get()
                .uri("${QUERY_GHOST_API}?songmd5=${md5}&mode=top&targetid=${lr2irUserId}")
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

        val ghostData = LR2IRGhostData(name, option, seed, ghost)
        cacheService.setLR2IRGhostDataCache(md5, lr2irUserId, ghostData)
        return ghostData
    }
}
