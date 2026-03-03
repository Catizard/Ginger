package com.github.catizard.ginger.storage

import com.fasterxml.jackson.annotation.JsonIgnoreProperties

@JsonIgnoreProperties(ignoreUnknown = true)
class FSPath(
    val path: List<FSNode>,
    val baseIndex: Int? = null,
    val children: List<FSNode>,
)

@JsonIgnoreProperties(ignoreUnknown = true)
class FSNode(
    val id: String? = null,
    val type: String,
    val path: String,
    val name: String,
    val created: String,
    val modified: String,
    val modeString: String? = null,
    val modeOctal: String? = null,
    val createdBy: String? = null,
    val fileSize: Int? = null,
    val fileType: String? = null,
)

