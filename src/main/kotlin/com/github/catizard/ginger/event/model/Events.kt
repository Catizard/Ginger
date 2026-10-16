package com.github.catizard.ginger.event.model

data class PackageUploadEvent(
    val actor: String,
    val fileName: String,
)

data class PackageDeleteEvent(
    val actor: String,
    val fileNames: List<String> = emptyList(),
)
