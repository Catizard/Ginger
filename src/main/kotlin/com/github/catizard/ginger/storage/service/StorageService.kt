package com.github.catizard.ginger.storage.service

import com.github.catizard.ginger.files.FileEntry
import com.github.catizard.ginger.storage.FSPath
import org.springframework.beans.factory.annotation.Value
import org.springframework.http.HttpHeaders
import org.springframework.stereotype.Service
import org.springframework.web.client.RestClient
import org.springframework.web.client.body
import org.springframework.web.util.UriUtils
import java.io.FileNotFoundException
import java.util.Base64

@Service
class StorageService(@Value($$"${storage.api.key}") private val apiKey: String) {
    private val restClient = RestClient.builder()
        .baseUrl(API_ENDPOINT)
        .defaultHeaders {
            it.setBasicAuth("", apiKey)
        }
        .build()

    companion object {
        private const val API_ENDPOINT = "https://pixeldrain.net/api"
        private const val ROOT_DIRECTORY = "/me/BMS";
        private const val DOWNLOAD_URL_BASE = "https://pixeldrain.com/api/filesystem"
    }

    fun fsGetRoot(): FSPath {
        return fsGetNode(ROOT_DIRECTORY)
    }

    fun fsGetNode(path: String): FSPath {
        return restClient.get().uri("${fsPathURL(path)}?stat").retrieve().body<FSPath>() ?: throw FileNotFoundException()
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