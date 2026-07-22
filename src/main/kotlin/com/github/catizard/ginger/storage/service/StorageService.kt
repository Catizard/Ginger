package com.github.catizard.ginger.storage.service

import com.github.catizard.ginger.storage.FSPath
import org.springframework.beans.factory.annotation.Value
import org.springframework.stereotype.Service
import org.springframework.web.client.RestClient
import org.springframework.web.client.body
import org.springframework.web.util.UriUtils
import tools.jackson.databind.ObjectMapper
import java.io.FileNotFoundException

@Service
class StorageService(
    @Value($$"${storage.api.key}") private val apiKey: String,
    private val objectMapper: ObjectMapper
) {
    private val restClient = RestClient.builder()
        .baseUrl(API_ENDPOINT)
        .defaultHeaders {
            it.setBasicAuth("", apiKey)
        }
        .build()

    companion object {
        private const val API_ENDPOINT = "https://pixeldrain.net/api"
        private const val ROOT_DIRECTORY = "/me/BMS";
    }

    fun fsGetRoot(): FSPath {
        return fsGetNode(ROOT_DIRECTORY)
    }

    fun fsGetNode(path: String): FSPath {
        return restClient.get().uri("${fsPathURL(path)}?stat").retrieve().body<FSPath>() ?: throw FileNotFoundException()
    }

    fun fsRemove(path: String) {
        restClient.delete()
            .uri(fsPathURL(path))
            .exchange { _, response ->
                val statusCode = response.statusCode
                if (statusCode.isError) {
                    val errorBody = response.bodyTo(String::class.java) ?: "(no body)"
                    throw RuntimeException("DELETE failed with $statusCode: $errorBody")
                }
            }
    }

    private fun fsPathURL(path: String): String {
        val path = if (path.isEmpty()) {
            ""
        } else if (!path.startsWith("/")) {
            "/$path"
        } else {
            path
        }
        return "/filesystem/${fsEncodePath(path)}"
    }

    private fun fsEncodePath(path: String): String {
        return path.split("/").joinToString("/") { UriUtils.encodePathSegment(it, Charsets.UTF_8) }
    }
}

class GenericResponse(
    val value: String,
    val message: String
)