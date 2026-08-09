package com.github.catizard.ginger.storage.service

import com.github.catizard.ginger.storage.FSPath

interface StorageService {
    fun getRoot(): FSPath

    fun stat(path: String): FSPath

    fun buildDownloadURL(directoryID: String, fileName: String): String

    fun buildImageURL(directoryID: String, publicID: String, fileName: String): String

    fun delete(path: String)
}