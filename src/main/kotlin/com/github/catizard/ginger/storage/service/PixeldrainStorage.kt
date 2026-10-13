package com.github.catizard.ginger.storage.service

import com.github.catizard.ginger.storage.FSPath
import org.springframework.beans.factory.annotation.Value
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty
import org.springframework.stereotype.Service
import org.springframework.web.client.RestClient
import org.springframework.web.client.body
import org.springframework.web.util.UriUtils
import java.io.FileNotFoundException

@Service
@ConditionalOnProperty(name = ["storage.type"], havingValue = "pixeldrain", matchIfMissing = true)
class PixeldrainStorage(@Value($$"${storage.api.key}") private val apiKey: String) : StorageService {
    private val restClient = RestClient.builder()
        .baseUrl(API_ENDPOINT)
        .defaultHeaders {
            it.setBasicAuth("", apiKey)
        }
        .build()

    companion object {
        private const val PD_ENDPOINT = "https://pixeldrain.net"
        private const val API_ENDPOINT = "${PD_ENDPOINT}/api"
        private const val ROOT_DIRECTORY = "BMS";
    }

    override fun getRoot(): FSPath {
        return stat("")
    }

    override fun stat(path: String): FSPath {
        val fullpath = "${ROOT_DIRECTORY}/${path}"
        return restClient.get().uri("${fsPathURL(fullpath)}?stat").retrieve().body<FSPath>()
            ?: throw FileNotFoundException()
    }

    override fun delete(path: String) {
        restClient.delete()
            .uri(fsPathURL("${ROOT_DIRECTORY}/${path}"))
            .exchange { _, response ->
                val statusCode = response.statusCode
                if (statusCode.isError) {
                    val errorBody = response.bodyTo(String::class.java) ?: "(no body)"
                    throw RuntimeException("DELETE failed with $statusCode: $errorBody")
                }
            }
    }

    override fun buildDownloadURL(directoryID: String, fileName: String, buildDirectURL: Boolean): String {
        if (buildDirectURL) return "${API_ENDPOINT}/filesystem/${directoryID}/${UriUtils.encodePathSegment(fileName, "UTF-8")}"
        return "${PD_ENDPOINT}/d/${directoryID}/${UriUtils.encodePathSegment(fileName, "UTF-8")}"
    }

    override fun buildImageURL(directoryID: String, publicID: String, fileName: String): String {
        return "${API_ENDPOINT}/filesystem/${directoryID}/${publicID}_${fileName}";
    }

    private fun fsPathURL(path: String): String {
        val path = if (path.isEmpty()) {
            ""
        } else if (!path.startsWith("/")) {
            "/$path"
        } else {
            path
        }
        return "/filesystem/me${path}"
    }
}