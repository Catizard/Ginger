package com.github.catizard.ginger.storage.service

import com.github.catizard.ginger.storage.FSPath

interface StorageService {
    fun getRoot(): FSPath

    fun stat(path: String): FSPath

    /**
     * buildDownloadURL crafts a download link to the target file
     *
     * @param buildDirectURL when flagged, the url is forced to be a direct download link; otherwise the download link
     *  could be an intermediate page. For example, pixeldrain's file share page
     */
    fun buildDownloadURL(directoryID: String, fileName: String, buildDirectURL: Boolean = false): String

    fun buildImageURL(directoryID: String, publicID: String, fileName: String): String

    fun delete(path: String)
}