package com.github.catizard.ginger.lr2ir.service

import com.github.catizard.ginger.lr2ir.LR2IRGhostDataVo
import com.github.catizard.ginger.lr2ir.LR2IRRanking
import com.github.catizard.ginger.lr2ir.LR2IRScoreData
import com.github.catizard.ginger.lr2ir.LR2IRSongData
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

/**
 * Crawling the LR2IR data like score, ghost, etc...
 */
@Service
class LR2IRCrawlingService {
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
    }

    /**
     * Send http request to get score data from lr2ir service
     *
     * Please note that the endpoint this function used doesn't return the full score data back! It only has
     * `PGreat`, `Great` and `MinBP`. If we want the full data we need to scrape the html response from lr2ir
     *
     * @param md5 chart's md5 hash
     * @throws java.io.FileNotFoundException when failed to send http request or no response from lr2ir
     * @see crawlScoreData
     */
    @Throws(FileNotFoundException::class)
    fun fetchScoreData(md5: String): List<LR2IRScoreData> {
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

        return ranking.score
    }

    /**
     * Send http request to get ghost data from lr2ir service.
     *
     * @param md5 chart's md5 hash
     * @param playerId lr2ir user's id
     */
    fun fetchGhostData(md5: String, playerId: String): LR2IRGhostDataVo {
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

        return LR2IRGhostDataVo(name, option, seed, ghost)
    }

    fun crawlScoreData(md5: String): LR2IRScoreData {
        // TODO: This is actually a very bad idea because you simply cannot get all ranking scores
        //  under exactly one request. LR2IR's design forces us to crawl the pages looply
        TODO()
    }
}