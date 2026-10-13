package com.github.catizard.ginger.storage.service

import com.github.catizard.ginger.storage.FSPath
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty
import org.springframework.stereotype.Service
import org.springframework.web.client.RestClient
import org.springframework.web.client.body
import org.springframework.web.util.UriUtils
import java.io.FileNotFoundException

@Service
@ConditionalOnProperty(name = ["storage.type"], havingValue = "local")
class GingerStorage : StorageService {
    private val restClient = RestClient.builder().build()

    companion object {
        private const val API_ENDPOINT = "http://127.0.0.1:14223";
        private const val ROOT_DIRECTORY = "BMS";
    }

    override fun getRoot(): FSPath {
        return stat(ROOT_DIRECTORY)
    }

    override fun stat(path: String): FSPath {
        return restClient.get().uri("${ROOT_DIRECTORY}/stat/${path}").retrieve().body<FSPath>()
            ?: throw FileNotFoundException()
    }

    override fun delete(path: String) {
        restClient.get()
            .uri(("${ROOT_DIRECTORY}/rm/${path}"))
            .exchange { _, response ->
                val statusCode = response.statusCode
                if (statusCode.isError) {
                    val errorBody = response.bodyTo(String::class.java) ?: "(no body)"
                    throw RuntimeException("DELETE failed with $statusCode: $errorBody")
                }
            }
    }

    override fun buildDownloadURL(directoryID: String, fileName: String, buildDirectURL: Boolean): String {
        return "${API_ENDPOINT}/filesystem/${directoryID}/${UriUtils.encodePathSegment(fileName, "UTF-8")}"
    }

    override fun buildImageURL(directoryID: String, publicID: String, fileName: String): String {
        return "${API_ENDPOINT}/filesystem/${directoryID}/${publicID}_${fileName}"
    }
}