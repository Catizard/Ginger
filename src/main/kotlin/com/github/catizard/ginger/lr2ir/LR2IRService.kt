package com.github.catizard.ginger.lr2ir

import com.github.catizard.ginger.cache.CacheService
import kotlinx.serialization.serializer
import nl.adaptivity.xmlutil.serialization.XML
import org.springframework.http.HttpHeaders
import org.springframework.stereotype.Service
import org.springframework.web.client.RestClient
import org.springframework.web.client.body
import java.io.FileNotFoundException

@Service
class LR2IRService(val cacheService: CacheService) {
    companion object {
        private val LR2IR_SERVICE_URL = "http://dream-pro.info/~lavalse/LR2IR/2"
        private val QUERY_SCORE_API = "/getrankingxml.cgi"
        private val restClient: RestClient = RestClient.builder()
            .baseUrl(LR2IR_SERVICE_URL)
            .defaultHeaders {
                it.add(HttpHeaders.CONTENT_TYPE, "application/x-www-form-urlencoded")
                it.add(HttpHeaders.CONNECTION, "close")
            }
            .build()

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
        val ranking = XML.decodeFromString(serializer<LR2IRRanking>(), xmlData)

        val scores = ranking.score
        listener.forEach { it.listen(md5, scores) }
        return scores
    }
}
